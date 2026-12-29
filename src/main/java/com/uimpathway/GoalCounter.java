package com.uimpathway;

import java.util.Arrays;
import net.runelite.api.Experience;
import net.runelite.api.Skill;

/**
 * Live counter for the chosen goal. Counts whatever the goal counts —
 * XP and laps/units, GP, kills and dry streak, or the drop itself —
 * detected from game events fed in by the plugin. Pure logic, unit-tested.
 *
 * Rates are seeded immediately (typical rate from the data, or the player's
 * saved learned rate) and blend towards the live session rate, so the ETA
 * shows a number from the first second and keeps updating. Breaks pause
 * the active clock: gaps over two minutes count as two minutes.
 */
final class GoalCounter
{
	private static final long MAX_GAP_MS = 120_000L;

	/** Seeded, break-aware rate tracker for one quantity (XP, GP, kills). */
	static final class Rate
	{
		private double seedRate;
		private double displayedRate;
		private long sessionGain;
		private long activeMs;
		private long lastGainAt;
		private final long blendGain;

		Rate(double seedRate, long blendGain)
		{
			this.seedRate = seedRate;
			this.displayedRate = seedRate;
			this.blendGain = Math.max(1, blendGain);
		}

		void reseed(double rate)
		{
			if (rate > 0)
			{
				seedRate = rate;
				if (displayedRate <= 0)
				{
					displayedRate = rate;
				}
			}
		}

		void gain(long amount, long nowMs)
		{
			if (amount <= 0)
			{
				return;
			}
			if (sessionGain > 0)
			{
				activeMs += Math.min(Math.max(0, nowMs - lastGainAt), MAX_GAP_MS);
			}
			sessionGain += amount;
			lastGainAt = nowMs;
		}

		double liveRate()
		{
			if (sessionGain <= 0 || activeMs < 30_000L)
			{
				return 0;
			}
			return sessionGain * 3_600_000.0 / activeMs;
		}

		/** Smoothed rate per hour; call regularly so the ETA stays live. */
		double rate()
		{
			double live = liveRate();
			double target = seedRate;
			if (live > 0)
			{
				double weight = Math.min(1.0, sessionGain / (double) blendGain);
				target = seedRate * (1.0 - weight) + live * weight;
			}
			if (displayedRate <= 0)
			{
				displayedRate = target;
			}
			else
			{
				displayedRate += (target - displayedRate) * 0.15;
			}
			return displayedRate;
		}

		long sessionGain()
		{
			return sessionGain;
		}

		long activeMs()
		{
			return activeMs;
		}
	}

	private Upgrade goal;
	private Rate rate;
	private int lastXp = -1;
	private long lastCoins = -1;
	private long sessionCoinsDelta;
	private int sessionKc;
	private int dryKc;
	private boolean dropSeen;
	private long startedAt;

	/** Start counting a (new) chosen goal. savedRate wins over typical. */
	void setGoal(Upgrade goal, double savedRate, long nowMs)
	{
		this.goal = goal;
		this.lastXp = -1;
		this.lastCoins = -1;
		this.sessionCoinsDelta = 0;
		this.sessionKc = 0;
		this.dryKc = 0;
		this.dropSeen = false;
		this.startedAt = nowMs;
		double seed = savedRate > 0 ? savedRate : goal.counterRate;
		long blend = goal.counter == Upgrade.CounterKind.GP ? 100_000L : 20_000L;
		if (goal.counter == Upgrade.CounterKind.KC || goal.counter == Upgrade.CounterKind.DROP)
		{
			seed = goal.kcPerHour;
			blend = 20;
		}
		this.rate = new Rate(seed, blend);
	}

	Upgrade goal()
	{
		return goal;
	}

	void onXp(Skill skill, int totalXp, long nowMs)
	{
		if (goal == null || goal.counter != Upgrade.CounterKind.XP
			|| skill != goal.counterSkill)
		{
			return;
		}
		if (lastXp < 0)
		{
			lastXp = totalXp;
			return;
		}
		int delta = totalXp - lastXp;
		lastXp = totalXp;
		rate.gain(delta, nowMs);
	}

	void onCoins(long coins, long nowMs)
	{
		if (goal == null || goal.counter != Upgrade.CounterKind.GP)
		{
			return;
		}
		if (lastCoins < 0)
		{
			lastCoins = coins;
			return;
		}
		long delta = coins - lastCoins;
		lastCoins = coins;
		if (delta > 0)
		{
			sessionCoinsDelta += delta;
			rate.gain(delta, nowMs);
		}
	}

	/** A named NPC died. Returns true when it counts for this goal. */
	boolean onKill(String npcName, long nowMs)
	{
		if (goal == null || npcName == null)
		{
			return false;
		}
		if (goal.counter != Upgrade.CounterKind.KC
			&& goal.counter != Upgrade.CounterKind.DROP)
		{
			return false;
		}
		for (String name : goal.kcNpcs)
		{
			if (name.equalsIgnoreCase(npcName))
			{
				sessionKc++;
				dryKc++;
				rate.gain(1, nowMs);
				return true;
			}
		}
		return false;
	}

	/** An item entered possession (inventory/equipment/looting bag/ground). */
	boolean onItem(int itemId)
	{
		if (goal == null)
		{
			return false;
		}
		for (int id : goal.dropItems)
		{
			if (id == itemId)
			{
				dropSeen = true;
				dryKc = 0;
				return true;
			}
		}
		return false;
	}

	boolean isDropSeen()
	{
		return dropSeen;
	}

	int sessionKc()
	{
		return sessionKc;
	}

	int dryKc()
	{
		return dryKc;
	}

	long sessionCoinsDelta()
	{
		return sessionCoinsDelta;
	}

	double currentRate()
	{
		return rate == null ? 0 : rate.rate();
	}

	long sessionGain()
	{
		return rate == null ? 0 : rate.sessionGain();
	}

	/** Overlay progress line for the chosen goal, or null. */
	String progressLine(AccountState state, Engine.Eval eval)
	{
		if (goal == null)
		{
			return null;
		}
		switch (goal.counter)
		{
			case XP:
			{
				long target = Experience.getXpForLevel(goal.counterLevel);
				long left = Math.max(0, target - state.xp(goal.counterSkill));
				StringBuilder sb = new StringBuilder()
					.append(goal.counterSkill.getName()).append(' ')
					.append(state.level(goal.counterSkill)).append('/')
					.append(goal.counterLevel).append(" · ")
					.append(Engine.fmt(left)).append(" XP left");
				if (goal.unitXp > 0 && left > 0)
				{
					long unitsLeft = (long) Math.ceil(left / goal.unitXp);
					sb.append(" · ").append(Engine.fmt(unitsLeft)).append(' ')
						.append(goal.unitName).append(" left");
				}
				return sb.toString();
			}
			case GP:
				return Engine.fmt(Math.min(state.coins, goal.gpTarget)) + " / "
					+ Engine.fmt(goal.gpTarget) + " GP"
					+ (sessionCoinsDelta > 0
						? " · +" + Engine.fmt(sessionCoinsDelta) + " this session" : "");
			case KC:
				return "KC " + sessionKc + " · dry " + dryKc
					+ (dropSeen ? " · drop received" : "");
			case DROP:
				return dropSeen ? "Drop received"
					: "Waiting for drop" + (goal.kcNpcs.length > 0 ? " · KC " + sessionKc : "");
			default:
				return eval == null ? null : eval.progress;
		}
	}

	/**
	 * Completion fraction 0..1 for progress bars, or -1 when the goal has
	 * no meaningful denominator (kill/drop grinds, manual toggles).
	 */
	double progressFraction(AccountState state, Engine.Eval eval)
	{
		if (eval == null)
		{
			return -1;
		}
		if (eval.unlocked)
		{
			return 1;
		}
		Upgrade u = eval.upgrade;
		switch (u.counter)
		{
			case XP:
			{
				long target = Experience.getXpForLevel(u.counterLevel);
				return target <= 0 ? -1
					: clamp01(state.xp(u.counterSkill) / (double) target);
			}
			case GP:
				return u.gpTarget <= 0 ? -1
					: clamp01(state.coins / (double) u.gpTarget);
			default:
				if (u.detectQuestPoints > 0)
				{
					return clamp01(state.questPoints / (double) u.detectQuestPoints);
				}
				if (u.detectTotalLevel > 0)
				{
					return clamp01(state.totalLevel / (double) u.detectTotalLevel);
				}
				return -1;
		}
	}

	private static double clamp01(double value)
	{
		return Math.max(0, Math.min(1, value));
	}

	/** Overlay ETA line, or null when the goal has no rate-based ETA. */
	String etaLine(AccountState state, long nowMs)
	{
		if (goal == null)
		{
			return null;
		}
		switch (goal.counter)
		{
			case XP:
			{
				long left = Math.max(0,
					Experience.getXpForLevel(goal.counterLevel) - state.xp(goal.counterSkill));
				double r = currentRate();
				if (left <= 0 || r <= 0)
				{
					return null;
				}
				StringBuilder sb = new StringBuilder(formatEta(left / r))
					.append(" at ").append(formatRate(r)).append(" XP/h");
				if (goal.unitXp > 0)
				{
					sb.append(" · ").append(Math.round(r / goal.unitXp)).append(' ')
						.append(goal.unitName).append("/h");
				}
				return sb.toString();
			}
			case GP:
			{
				long left = Math.max(0, goal.gpTarget - state.coins);
				double r = currentRate();
				if (left <= 0 || r <= 0)
				{
					return null;
				}
				return formatEta(left / r) + " at " + formatRate(r) + " GP/h";
			}
			case KC:
			case DROP:
			{
				double r = currentRate();
				if (r <= 0)
				{
					return null;
				}
				return Math.round(r) + " KC/h · session " + formatDuration(nowMs - startedAt);
			}
			default:
				return null;
		}
	}

	static String formatEta(double hours)
	{
		long totalMinutes = Math.max(1L, Math.round(hours * 60.0));
		if (totalMinutes >= 60)
		{
			return "~" + (totalMinutes / 60) + "h "
				+ String.format("%02dm", totalMinutes % 60);
		}
		return "~" + totalMinutes + "m";
	}

	static String formatDuration(long ms)
	{
		long minutes = Math.max(0, ms / 60_000L);
		if (minutes >= 60)
		{
			return (minutes / 60) + "h " + String.format("%02dm", minutes % 60);
		}
		return minutes + "m";
	}

	static String formatRate(double perHour)
	{
		if (perHour >= 1000)
		{
			return String.format("%.1fk", perHour / 1000.0);
		}
		return String.valueOf(Math.round(perHour));
	}

	@Override
	public String toString()
	{
		return "GoalCounter[" + (goal == null ? "none" : goal.id)
			+ " kc=" + sessionKc + " dry=" + dryKc
			+ " drop=" + dropSeen + " npcs=" + Arrays.toString(
				goal == null ? new String[0] : goal.kcNpcs) + "]";
	}
}
