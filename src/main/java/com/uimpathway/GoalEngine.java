package com.uimpathway;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.runelite.api.Experience;
import net.runelite.api.Quest;

/** Pure evaluation logic: completion, progress, missing requirements. */
final class GoalEngine
{
	static final class Evaluation
	{
		final PathwayGoal goal;
		final int step;
		final boolean complete;
		final List<String> missing;
		final int missingLevels;
		final long xpRemaining;
		final String progress;

		Evaluation(PathwayGoal goal, int step, boolean complete, List<String> missing,
			int missingLevels, long xpRemaining, String progress)
		{
			this.goal = goal;
			this.step = step;
			this.complete = complete;
			this.missing = missing;
			this.missingLevels = missingLevels;
			this.xpRemaining = xpRemaining;
			this.progress = progress;
		}

		boolean canDoNow()
		{
			return !complete && missing.isEmpty();
		}

		boolean almostThere()
		{
			return !complete && !missing.isEmpty() && (missingLevels > 0 && missingLevels <= 5
				|| missing.size() == 1);
		}
	}

	private GoalEngine()
	{
	}

	static Evaluation evaluate(PathwayGoal goal, int step, AccountSnapshot snap)
	{
		boolean complete = isComplete(goal, snap);
		List<String> missing = new ArrayList<>();
		int missingLevels = 0;
		for (PathwayGoal.Req req : goal.reqs)
		{
			if (req.skill != null)
			{
				int have = snap.level(req.skill);
				if (have < req.level)
				{
					missingLevels += req.level - have;
					missing.add(req.level + " " + req.skill.getName() + " (have " + have + ")");
				}
			}
			else if (req.quest != null && !snap.finishedQuests.contains(req.quest))
			{
				missing.add(req.quest.getName());
			}
		}

		long xpRemaining = 0;
		String progress;
		if (!goal.targets.isEmpty())
		{
			StringBuilder sb = new StringBuilder();
			for (PathwayGoal.Target t : goal.targets)
			{
				int have = snap.level(t.skill);
				long left = Math.max(0L, (long) Experience.getXpForLevel(t.level) - snap.xp(t.skill));
				xpRemaining += left;
				if (sb.length() > 0)
				{
					sb.append(" · ");
				}
				sb.append(t.skill.getName()).append(' ').append(have).append('/').append(t.level);
				if (left > 0)
				{
					sb.append(" · ").append(formatNumber(left)).append(" XP left");
				}
			}
			progress = sb.toString();
		}
		else if (!goal.quests.isEmpty())
		{
			int done = 0;
			for (Quest q : goal.quests)
			{
				if (snap.finishedQuests.contains(q))
				{
					done++;
				}
			}
			progress = goal.quests.size() == 1
				? (done == 1 ? "Quest finished" : "Quest not finished")
				: done + "/" + goal.quests.size() + " quests finished";
			if (goal.questPoints > 0)
			{
				progress += " · " + snap.questPoints + "/" + goal.questPoints + " QP";
			}
		}
		else if (goal.diaryVarbit >= 0)
		{
			progress = complete ? "Diary tier complete" : "Diary tier not complete";
		}
		else if (goal.totalLevel > 0)
		{
			progress = formatNumber(snap.totalLevel) + "/" + formatNumber(goal.totalLevel) + " total";
		}
		else if (goal.questPoints > 0)
		{
			progress = snap.questPoints + "/" + goal.questPoints + " QP";
		}
		else
		{
			progress = complete ? "Done" : "Tick it in the panel when done";
		}

		return new Evaluation(goal, step, complete, missing, missingLevels, xpRemaining, progress);
	}

	static boolean isComplete(PathwayGoal goal, AccountSnapshot snap)
	{
		if (snap.manualTicks.contains(goal.id))
		{
			return true;
		}
		if (goal.isManual())
		{
			return false;
		}
		for (PathwayGoal.Target t : goal.targets)
		{
			if (snap.level(t.skill) < t.level)
			{
				return false;
			}
		}
		for (Quest q : goal.quests)
		{
			if (!snap.finishedQuests.contains(q))
			{
				return false;
			}
		}
		if (goal.diaryVarbit >= 0 && !snap.completedDiaryVarbits.contains(goal.diaryVarbit))
		{
			return false;
		}
		if (goal.questPoints > 0 && snap.questPoints < goal.questPoints)
		{
			return false;
		}
		return goal.totalLevel <= 0 || snap.totalLevel >= goal.totalLevel;
	}

	static List<Evaluation> evaluateAll(List<PathwayGoal> goals, AccountSnapshot snap)
	{
		List<Evaluation> out = new ArrayList<>(goals.size());
		for (int i = 0; i < goals.size(); i++)
		{
			out.add(evaluate(goals.get(i), i + 1, snap));
		}
		return out;
	}

	/** The current goal: first incomplete goal on the pathway. */
	static Evaluation currentGoal(List<Evaluation> evals)
	{
		for (Evaluation e : evals)
		{
			if (!e.complete)
			{
				return e;
			}
		}
		return null;
	}

	/** Incomplete goals in the next stretch whose requirements are already met. */
	static List<Evaluation> canDoNow(List<Evaluation> evals, int lookAhead)
	{
		List<Evaluation> out = new ArrayList<>();
		int seen = 0;
		for (Evaluation e : evals)
		{
			if (e.complete)
			{
				continue;
			}
			if (++seen > lookAhead)
			{
				break;
			}
			if (e.canDoNow())
			{
				out.add(e);
			}
		}
		return out;
	}

	static List<Evaluation> almostThere(List<Evaluation> evals, int lookAhead)
	{
		List<Evaluation> out = new ArrayList<>();
		int seen = 0;
		for (Evaluation e : evals)
		{
			if (e.complete)
			{
				continue;
			}
			if (++seen > lookAhead)
			{
				break;
			}
			if (e.almostThere())
			{
				out.add(e);
			}
		}
		out.sort((a, b) -> Integer.compare(
			a.missingLevels == 0 ? 99 : a.missingLevels,
			b.missingLevels == 0 ? 99 : b.missingLevels));
		return out;
	}

	static String formatNumber(long n)
	{
		return NumberFormat.getIntegerInstance(Locale.US).format(n);
	}
}
