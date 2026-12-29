package com.uimpathway;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * On-demand "What should I do?" — a deterministic rules engine over the
 * upgrade graph. No network, no model calls: it scores every locked upgrade
 * against the live account state (stats, quests, inventory, unlocks) and
 * returns ONE best answer with unlock-chain reasoning.
 *
 * Score = impact value
 *       + downstream unlocks it gates (direct dependents, weighted)
 *       + prerequisites already met (strong bonus; missing ones penalised
 *         by how far away they are)
 *       - estimated hours to obtain
 *       - distance from the current frontier in pathway order
 */
final class Advisor28
{
	static final class Answer
	{
		final Engine.Eval eval;
		final String headline;
		final String why;
		final String unlocksNext;
		final double score;

		Answer(Engine.Eval eval, String headline, String why, String unlocksNext, double score)
		{
			this.eval = eval;
			this.headline = headline;
			this.why = why;
			this.unlocksNext = unlocksNext;
			this.score = score;
		}
	}

	private Advisor28()
	{
	}

	static Answer recommend(List<Upgrade> upgrades, List<Engine.Eval> evals, AccountState state)
	{
		return recommend(upgrades, evals, state, null, System.currentTimeMillis());
	}

	/**
	 * With repeatables factored in: a ready birdhouse run or herb patch is
	 * the best next thing — it is minutes of work that resets a timer —
	 * then the best upgrade after it.
	 */
	static Answer recommend(List<Upgrade> upgrades, List<Engine.Eval> evals,
		AccountState state, Repeatables repeatables, long nowMs)
	{
		Answer bestUpgrade = recommendUpgrade(upgrades, evals, state);
		if (repeatables != null && bestUpgrade != null)
		{
			if (repeatables.birdhousesReady(nowMs))
			{
				return new Answer(bestUpgrade.eval, "Birdhouse run",
					"Birdhouses are ready: passive Hunter XP, nests and seeds for a "
						+ "few minutes' work, and the 50-minute timer restarts. Then: "
						+ bestUpgrade.headline + ".",
					bestUpgrade.unlocksNext, bestUpgrade.score + 1000);
			}
			if (repeatables.herbPatchesReady(nowMs))
			{
				return new Answer(bestUpgrade.eval, "Herb run",
					"Herb patches are ready. Harvest and replant now so the next "
						+ "80-minute cycle is already growing while you do "
						+ bestUpgrade.headline + ".",
					bestUpgrade.unlocksNext, bestUpgrade.score + 1000);
			}
		}
		return bestUpgrade;
	}

	private static Answer recommendUpgrade(List<Upgrade> upgrades,
		List<Engine.Eval> evals, AccountState state)
	{
		Engine.Eval frontier = Engine.frontier(evals);
		int frontierIndex = frontier == null ? upgrades.size() : frontier.index;

		// Direct dependents: how many later upgrades list this one as a prereq.
		Map<String, List<Upgrade>> dependents = new HashMap<>();
		for (Upgrade u : upgrades)
		{
			for (String reqId : u.upgradeReqs)
			{
				dependents.computeIfAbsent(reqId, k -> new ArrayList<>()).add(u);
			}
		}
		Map<String, Boolean> unlockedById = new HashMap<>();
		for (Engine.Eval e : evals)
		{
			unlockedById.put(e.upgrade.id, e.unlocked);
		}

		Answer best = null;
		for (Engine.Eval e : evals)
		{
			if (e.unlocked)
			{
				continue;
			}
			Upgrade u = e.upgrade;
			double score = u.value * 10.0;

			List<Upgrade> deps = dependents.getOrDefault(u.id, new ArrayList<>());
			int lockedDeps = 0;
			for (Upgrade dep : deps)
			{
				if (!Boolean.TRUE.equals(unlockedById.get(dep.id)))
				{
					lockedDeps++;
				}
			}
			score += lockedDeps * 6.0;

			if (e.prereqsMet())
			{
				score += 40.0;
			}
			else
			{
				// Missing prerequisites push it down, scaled by distance:
				// a few levels away is a detour, a quest chain is a wall.
				score -= 25.0 + e.missingLevels * 1.5 + (e.missing.size() - 1) * 8.0;
			}

			score -= Math.min(30.0, u.estHours * 1.2);
			score -= Math.max(0, e.index - frontierIndex) * 0.35;

			// Already part-way there (XP/GP progress) is worth finishing.
			if (u.counter == Upgrade.CounterKind.XP && e.xpRemaining > 0
				&& u.counterRate > 0 && e.xpRemaining / u.counterRate < 1.0)
			{
				score += 12.0;
			}
			if (u.counter == Upgrade.CounterKind.GP && u.gpTarget > 0
				&& state.coins >= u.gpTarget * 0.75)
			{
				score += 12.0;
			}

			if (best == null || score > best.score)
			{
				best = new Answer(e, headline(e), why(e, state),
					unlocksNext(u, deps, unlockedById), score);
			}
		}
		return best;
	}

	private static String headline(Engine.Eval e)
	{
		return e.upgrade.title;
	}

	private static String why(Engine.Eval e, AccountState state)
	{
		Upgrade u = e.upgrade;
		StringBuilder sb = new StringBuilder(u.why);
		if (e.prereqsMet())
		{
			sb.append(" Prerequisites are met");
			if (u.estHours > 0)
			{
				sb.append(", roughly ").append(formatHours(u.estHours)).append(" to get");
			}
			sb.append(".");
		}
		else
		{
			sb.append(" Still needs: ").append(String.join(", ", e.missing)).append(".");
		}
		if (u.counter == Upgrade.CounterKind.XP && e.xpRemaining > 0)
		{
			sb.append(" ").append(Engine.fmt(e.xpRemaining)).append(" XP left.");
		}
		java.util.List<String> missing = GuideData.missingSupplies(u.id, state);
		if (!missing.isEmpty())
		{
			sb.append(" First get: ").append(String.join(", ", missing)).append(".");
		}
		return sb.toString();
	}

	private static String unlocksNext(Upgrade u, List<Upgrade> deps,
		Map<String, Boolean> unlockedById)
	{
		List<String> names = new ArrayList<>();
		for (Upgrade dep : deps)
		{
			if (!Boolean.TRUE.equals(unlockedById.get(dep.id)) && names.size() < 3)
			{
				names.add(dep.title);
			}
		}
		if (names.isEmpty())
		{
			return "";
		}
		return "Gates: " + String.join(", ", names) + ".";
	}

	static String formatHours(double hours)
	{
		if (hours < 1)
		{
			return Math.max(5, Math.round(hours * 60 / 5) * 5) + " min";
		}
		if (hours == Math.floor(hours))
		{
			return (long) hours + "h";
		}
		return String.format("%.1fh", hours);
	}
}
