package com.uimpathway;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.runelite.api.Experience;

/** Pure evaluation logic: unlock detection, prerequisites, progress text. */
final class Engine
{
	static final class Eval
	{
		final Upgrade upgrade;
		final int index;
		final boolean unlocked;
		/** True when the state comes from the player's own toggle. */
		final boolean overridden;
		final List<String> missing;
		final int missingLevels;
		final long xpRemaining;
		final String progress;

		Eval(Upgrade upgrade, int index, boolean unlocked, boolean overridden,
			List<String> missing, int missingLevels, long xpRemaining, String progress)
		{
			this.upgrade = upgrade;
			this.index = index;
			this.unlocked = unlocked;
			this.overridden = overridden;
			this.missing = missing;
			this.missingLevels = missingLevels;
			this.xpRemaining = xpRemaining;
			this.progress = progress;
		}

		boolean prereqsMet()
		{
			return missing.isEmpty();
		}
	}

	private Engine()
	{
	}

	static List<Eval> evaluateAll(List<Upgrade> upgrades, AccountState state)
	{
		Map<String, Upgrade> byId = new HashMap<>();
		for (Upgrade u : upgrades)
		{
			byId.put(u.id, u);
		}
		Map<String, Boolean> unlockedCache = new HashMap<>();
		List<Eval> out = new ArrayList<>(upgrades.size());
		for (int i = 0; i < upgrades.size(); i++)
		{
			out.add(evaluate(upgrades.get(i), i, state, byId, unlockedCache));
		}
		return out;
	}

	static Eval evaluate(Upgrade u, int index, AccountState state,
		Map<String, Upgrade> byId, Map<String, Boolean> unlockedCache)
	{
		boolean overridden = state.overrides.containsKey(u.id);
		boolean unlocked = isUnlocked(u, state, byId, unlockedCache);

		List<String> missing = new ArrayList<>();
		int missingLevels = 0;
		for (Upgrade.SkillReq req : u.skillReqs)
		{
			int have = state.level(req.skill);
			if (have < req.level)
			{
				missingLevels += req.level - have;
				missing.add(req.level + " " + req.skill.getName() + " (have " + have + ")");
			}
		}
		for (net.runelite.api.Quest quest : u.questReqs)
		{
			if (!state.finishedQuests.contains(quest))
			{
				missing.add(quest.getName());
			}
		}
		for (String reqId : u.upgradeReqs)
		{
			Upgrade req = byId.get(reqId);
			if (req != null && !isUnlocked(req, state, byId, unlockedCache))
			{
				missing.add(req.title);
			}
		}

		long xpRemaining = 0;
		String progress;
		if (unlocked)
		{
			progress = "Unlocked";
		}
		else if (u.counter == Upgrade.CounterKind.XP && u.counterSkill != null)
		{
			long target = Experience.getXpForLevel(u.counterLevel);
			xpRemaining = Math.max(0, target - state.xp(u.counterSkill));
			progress = u.counterSkill.getName() + " " + state.level(u.counterSkill)
				+ "/" + u.counterLevel + " · " + fmt(xpRemaining) + " XP left";
		}
		else if (u.counter == Upgrade.CounterKind.GP)
		{
			progress = fmt(Math.min(state.coins, u.gpTarget)) + " / " + fmt(u.gpTarget) + " GP";
		}
		else if (u.detectQuestPoints > 0)
		{
			progress = state.questPoints + " / " + u.detectQuestPoints + " quest points";
		}
		else if (u.detectTotalLevel > 0)
		{
			progress = "Total level " + fmt(state.totalLevel) + " / " + fmt(u.detectTotalLevel);
		}
		else if (!missing.isEmpty())
		{
			progress = "Needs: " + String.join(", ", missing);
		}
		else
		{
			progress = "Ready to get";
		}

		return new Eval(u, index, unlocked, overridden, missing, missingLevels,
			xpRemaining, progress);
	}

	/** Player toggle wins; otherwise any live detection signal counts. */
	static boolean isUnlocked(Upgrade u, AccountState state,
		Map<String, Upgrade> byId, Map<String, Boolean> cache)
	{
		Boolean cached = cache.get(u.id);
		if (cached != null)
		{
			return cached;
		}
		// Guard against prerequisite cycles in the data (tests assert none).
		cache.put(u.id, false);
		boolean unlocked = detect(u, state);
		cache.put(u.id, unlocked);
		return unlocked;
	}

	static boolean detect(Upgrade u, AccountState state)
	{
		Boolean override = state.overrides.get(u.id);
		if (override != null)
		{
			return override;
		}
		if (u.detectQuest != null && state.finishedQuests.contains(u.detectQuest))
		{
			return true;
		}
		if (u.detectDiaryVarbit >= 0 && state.diaryVarbits.contains(u.detectDiaryVarbit))
		{
			return true;
		}
		if (u.detectVarbit >= 0
			&& state.varbits.getOrDefault(u.detectVarbit, 0) >= u.detectVarbitValue)
		{
			return true;
		}
		if (u.detectItems.length > 0)
		{
			if (u.detectAllItems)
			{
				boolean all = true;
				for (int itemId : u.detectItems)
				{
					all &= state.hasItem(itemId);
				}
				if (all)
				{
					return true;
				}
			}
			else
			{
				for (int itemId : u.detectItems)
				{
					if (state.hasItem(itemId))
					{
						return true;
					}
				}
			}
		}
		if (u.detectSkill != null && state.level(u.detectSkill) >= u.detectLevel)
		{
			return true;
		}
		if (u.detectQuestPoints > 0 && state.questPoints >= u.detectQuestPoints)
		{
			return true;
		}
		return u.detectTotalLevel > 0 && state.totalLevel >= u.detectTotalLevel;
	}

	/** First locked upgrade in pathway order: the default suggestion. */
	static Eval frontier(List<Eval> evals)
	{
		for (Eval e : evals)
		{
			if (!e.unlocked)
			{
				return e;
			}
		}
		return null;
	}

	static int unlockedCount(List<Eval> evals)
	{
		int n = 0;
		for (Eval e : evals)
		{
			if (e.unlocked)
			{
				n++;
			}
		}
		return n;
	}

	static String fmt(long value)
	{
		return NumberFormat.getInstance(Locale.US).format(value);
	}
}
