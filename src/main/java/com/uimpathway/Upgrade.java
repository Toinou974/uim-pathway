package com.uimpathway;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import net.runelite.api.Quest;
import net.runelite.api.Skill;

/**
 * One big UIM upgrade/unlock on the pathway: a storage item, transport unlock,
 * gear piece, spellbook/prayer unlock, diary reward, skilling unlock or cape.
 * The plan is built around these nodes; levels and quests appear as
 * prerequisites or as the counter target of the node they unlock.
 *
 * Detection: completion is read from live game state wherever a reliable
 * signal exists (quest state, diary varbit, skill level, item present in
 * inventory/equipment/looting bag, unlock varbit, quest points, total level).
 * Anything else is manual, and every node can be overridden by the player's
 * own owned/not-owned toggle.
 */
final class Upgrade
{
	enum Category
	{
		STORAGE("Storage"),
		TRANSPORT("Transport"),
		GEAR("Gear"),
		SKILLING("Skilling"),
		UNLOCK("Unlock"),
		DIARY("Diary"),
		POH("Player-owned house"),
		CAPE("Cape");

		final String label;

		Category(String label)
		{
			this.label = label;
		}
	}

	/** What the overlay counts while this upgrade is the chosen goal. */
	enum CounterKind
	{
		/** XP to a skill level; optional unit (laps, runs) derived from XP. */
		XP,
		/** Coins held, tracked by GP delta. */
		GP,
		/** Kills of named NPCs, with dry streak towards a drop. */
		KC,
		/** Waiting for a specific item to arrive. */
		DROP,
		/** A quest to finish. */
		QUEST,
		/** An achievement diary tier to finish. */
		DIARY,
		/** An item to obtain (detected when it enters your possession). */
		ITEM,
		/** No automatic counter; progress is the player's toggle. */
		MANUAL
	}

	static final class SkillReq
	{
		final Skill skill;
		final int level;

		SkillReq(Skill skill, int level)
		{
			this.skill = skill;
			this.level = level;
		}
	}

	final String id;
	final String title;
	final Category category;
	/** Unlock-chain value: what this opens up. Never basic-mechanics filler. */
	final String why;
	/** How an Ultimate Ironman obtains it. */
	final String how;
	/** Rough hours to obtain from its prerequisites; used by Advisor28 scoring. */
	final double estHours;
	/** Relative impact weight 1-10; used by Advisor28 scoring. */
	final int value;

	// Prerequisites
	final List<SkillReq> skillReqs;
	final List<Quest> questReqs;
	final List<String> upgradeReqs;

	// Auto-detection (any one signal present = unlocked, unless overridden)
	final Quest detectQuest;
	final int detectDiaryVarbit;
	final int detectVarbit;
	final int detectVarbitValue;
	final int[] detectItems;
	final boolean detectAllItems;
	final Skill detectSkill;
	final int detectLevel;
	final int detectQuestPoints;
	final int detectTotalLevel;

	// Counter
	final CounterKind counter;
	final Skill counterSkill;
	final int counterLevel;
	/** Typical XP/hour (XP) or GP/hour (GP) seed for the ETA. */
	final double counterRate;
	/** XP per unit (e.g. per Agility lap); 0 = no unit line. */
	final double unitXp;
	final String unitName;
	final long gpTarget;
	final String[] kcNpcs;
	final double kcPerHour;
	final int[] dropItems;

	private Upgrade(Builder b)
	{
		this.id = b.id;
		this.title = b.title;
		this.category = b.category;
		this.why = b.why;
		this.how = b.how;
		this.estHours = b.estHours;
		this.value = b.value;
		this.skillReqs = Collections.unmodifiableList(new ArrayList<>(b.skillReqs));
		this.questReqs = Collections.unmodifiableList(new ArrayList<>(b.questReqs));
		this.upgradeReqs = Collections.unmodifiableList(new ArrayList<>(b.upgradeReqs));
		this.detectQuest = b.detectQuest;
		this.detectDiaryVarbit = b.detectDiaryVarbit;
		this.detectVarbit = b.detectVarbit;
		this.detectVarbitValue = b.detectVarbitValue;
		this.detectItems = b.detectItems;
		this.detectAllItems = b.detectAllItems;
		this.detectSkill = b.detectSkill;
		this.detectLevel = b.detectLevel;
		this.detectQuestPoints = b.detectQuestPoints;
		this.detectTotalLevel = b.detectTotalLevel;
		this.counter = b.counter;
		this.counterSkill = b.counterSkill;
		this.counterLevel = b.counterLevel;
		this.counterRate = b.counterRate;
		this.unitXp = b.unitXp;
		this.unitName = b.unitName;
		this.gpTarget = b.gpTarget;
		this.kcNpcs = b.kcNpcs;
		this.kcPerHour = b.kcPerHour;
		this.dropItems = b.dropItems;
	}

	boolean hasAutoDetect()
	{
		return detectQuest != null || detectDiaryVarbit >= 0 || detectVarbit >= 0
			|| detectItems.length > 0 || detectSkill != null
			|| detectQuestPoints > 0 || detectTotalLevel > 0;
	}

	static Builder b(String id, String title, Category category)
	{
		return new Builder(id, title, category);
	}

	static final class Builder
	{
		private final String id;
		private final String title;
		private final Category category;
		private String why = "";
		private String how = "";
		private double estHours = 2;
		private int value = 5;
		private final List<SkillReq> skillReqs = new ArrayList<>();
		private final List<Quest> questReqs = new ArrayList<>();
		private final List<String> upgradeReqs = new ArrayList<>();
		private Quest detectQuest;
		private int detectDiaryVarbit = -1;
		private int detectVarbit = -1;
		private int detectVarbitValue = 1;
		private int[] detectItems = new int[0];
		private boolean detectAllItems;
		private Skill detectSkill;
		private int detectLevel;
		private int detectQuestPoints;
		private int detectTotalLevel;
		private CounterKind counter = CounterKind.MANUAL;
		private Skill counterSkill;
		private int counterLevel;
		private double counterRate;
		private double unitXp;
		private String unitName;
		private long gpTarget;
		private String[] kcNpcs = new String[0];
		private double kcPerHour;
		private int[] dropItems = new int[0];

		private Builder(String id, String title, Category category)
		{
			this.id = id;
			this.title = title;
			this.category = category;
		}

		Builder why(String why)
		{
			this.why = why;
			return this;
		}

		Builder how(String how)
		{
			this.how = how;
			return this;
		}

		Builder est(double hours)
		{
			this.estHours = hours;
			return this;
		}

		Builder value(int value)
		{
			this.value = value;
			return this;
		}

		Builder reqSkill(Skill skill, int level)
		{
			skillReqs.add(new SkillReq(skill, level));
			return this;
		}

		Builder reqQuest(Quest... quests)
		{
			questReqs.addAll(Arrays.asList(quests));
			return this;
		}

		Builder reqUp(String... ids)
		{
			upgradeReqs.addAll(Arrays.asList(ids));
			return this;
		}

		/** Unlocked when this quest is finished. Counter: quest. */
		Builder quest(Quest quest)
		{
			this.detectQuest = quest;
			this.counter = CounterKind.QUEST;
			return this;
		}

		/** Unlocked when this diary-complete varbit is set. Counter: diary. */
		Builder diary(int varbit)
		{
			this.detectDiaryVarbit = varbit;
			this.counter = CounterKind.DIARY;
			return this;
		}

		/** Unlocked when this varbit reaches at least the given value. */
		Builder varbit(int varbit, int atLeast)
		{
			this.detectVarbit = varbit;
			this.detectVarbitValue = atLeast;
			return this;
		}

		/** Unlocked when any of these items is in your possession. */
		Builder item(int... itemIds)
		{
			this.detectItems = itemIds;
			if (counter == CounterKind.MANUAL)
			{
				counter = CounterKind.ITEM;
			}
			return this;
		}

		/** Unlocked only when all of these items are in your possession. */
		Builder itemsAll(int... itemIds)
		{
			this.detectItems = itemIds;
			this.detectAllItems = true;
			if (counter == CounterKind.MANUAL)
			{
				counter = CounterKind.ITEM;
			}
			return this;
		}

		/** XP counter to a skill level, seeded at a typical XP/hour. */
		Builder xp(Skill skill, int level, double typicalXpPerHour)
		{
			this.counter = CounterKind.XP;
			this.counterSkill = skill;
			this.counterLevel = level;
			this.counterRate = typicalXpPerHour;
			this.detectSkill = skill;
			this.detectLevel = level;
			return this;
		}

		/** XP counter that also reports units left (laps, runs, games). */
		Builder xpUnits(Skill skill, int level, double typicalXpPerHour,
			double xpPerUnit, String unitName)
		{
			xp(skill, level, typicalXpPerHour);
			this.unitXp = xpPerUnit;
			this.unitName = unitName;
			return this;
		}

		/** GP counter: hold this many coins, seeded at a typical GP/hour. */
		Builder gp(long target, double typicalGpPerHour)
		{
			this.counter = CounterKind.GP;
			this.gpTarget = target;
			this.counterRate = typicalGpPerHour;
			return this;
		}

		/** Kill counter for named NPCs; dropItems (optional) end the dry streak. */
		Builder kc(double kcPerHour, String... npcNames)
		{
			this.counter = CounterKind.KC;
			this.kcPerHour = kcPerHour;
			this.kcNpcs = npcNames;
			return this;
		}

		/** Item-drop counter: completes the moment the item arrives. */
		Builder drop(int... itemIds)
		{
			this.counter = CounterKind.DROP;
			this.dropItems = itemIds;
			if (detectItems.length == 0)
			{
				detectItems = itemIds;
			}
			return this;
		}

		Builder questPoints(int qp)
		{
			this.detectQuestPoints = qp;
			return this;
		}

		Builder totalLevel(int total)
		{
			this.detectTotalLevel = total;
			return this;
		}

		Upgrade build()
		{
			return new Upgrade(this);
		}
	}
}
