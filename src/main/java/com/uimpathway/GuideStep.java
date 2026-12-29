package com.uimpathway;

import net.runelite.api.Quest;
import net.runelite.api.Skill;
import net.runelite.api.coords.WorldPoint;

/**
 * One concrete step in a goal's "?" how-to guide. Steps are sequenced and
 * UIM-specific; each can carry highlight targets (items, NPC, object, ground
 * item), a destination for "Bring me there", an auto-advance detection
 * signal, and an inventory slot requirement that feeds the juggling advisor
 * (shown only inside the guide, on demand).
 */
final class GuideStep
{
	final String text;
	final int[] highlightItems;
	final String highlightNpc;
	final String highlightObject;
	final WorldPoint destination;
	final String destinationName;
	// Auto-advance detection (any one signal completes the step)
	final int detectItem;
	final Skill detectSkill;
	final int detectLevel;
	final Quest detectQuest;
	// Juggling advisor input: free slots this step's method needs
	final int freeSlotsNeeded;
	final String processAction;
	// Exact-number target shown live in the guide: current / goal (left).
	// Source is a varbit, an inventory item stack, a skill level, or the
	// coin stack; goal <= 0 means the step has no numeric target.
	final String targetLabel;
	final long targetGoal;
	final int targetVarbit;
	final int targetItem;
	final Skill targetSkill;
	final boolean targetCoins;
	// Supply this step instructs using. The adaptation layer checks the
	// live inventory first: never tell the player to use an item they do
	// not have without a preceding exact obtain step (or their owned
	// alternative).
	final int supplyItem;
	final int supplyQty;
	final String supplyName;
	final String obtainText;
	final int altItem;
	final String altName;

	private GuideStep(Builder b)
	{
		this.text = b.text;
		this.highlightItems = b.highlightItems;
		this.highlightNpc = b.highlightNpc;
		this.highlightObject = b.highlightObject;
		this.destination = b.destination;
		this.destinationName = b.destinationName;
		this.detectItem = b.detectItem;
		this.detectSkill = b.detectSkill;
		this.detectLevel = b.detectLevel;
		this.detectQuest = b.detectQuest;
		this.freeSlotsNeeded = b.freeSlotsNeeded;
		this.processAction = b.processAction;
		this.targetLabel = b.targetLabel;
		this.targetGoal = b.targetGoal;
		this.targetVarbit = b.targetVarbit;
		this.targetItem = b.targetItem;
		this.targetSkill = b.targetSkill;
		this.targetCoins = b.targetCoins;
		this.supplyItem = b.supplyItem;
		this.supplyQty = b.supplyQty;
		this.supplyName = b.supplyName;
		this.obtainText = b.obtainText;
		this.altItem = b.altItem;
		this.altName = b.altName;
	}

	boolean hasTarget()
	{
		return targetGoal > 0 && targetLabel != null;
	}

	/** Live current value for the target, or -1 when not readable. */
	long targetCurrent(AccountState state)
	{
		if (targetVarbit >= 0)
		{
			Integer v = state.varbits.get(targetVarbit);
			return v == null ? -1 : v;
		}
		if (targetItem > 0)
		{
			return state.itemCounts.getOrDefault(targetItem, 0);
		}
		if (targetSkill != null)
		{
			return state.level(targetSkill);
		}
		if (targetCoins)
		{
			return state.coins;
		}
		return -1;
	}

	/** "Label: 84 / 150 (66 left)" from live state, or null. */
	String targetLine(AccountState state)
	{
		if (!hasTarget())
		{
			return null;
		}
		long current = targetCurrent(state);
		if (current < 0)
		{
			return targetLabel + ": target " + Engine.fmt(targetGoal);
		}
		long left = Math.max(0, targetGoal - current);
		return targetLabel + ": " + Engine.fmt(Math.min(current, targetGoal))
			+ " / " + Engine.fmt(targetGoal)
			+ (left > 0 ? " (" + Engine.fmt(left) + " left)" : " (done)");
	}

	double targetFraction(AccountState state)
	{
		if (!hasTarget())
		{
			return -1;
		}
		long current = targetCurrent(state);
		if (current < 0)
		{
			return -1;
		}
		return Math.max(0, Math.min(1, current / (double) targetGoal));
	}

	boolean isComplete(AccountState state)
	{
		if (detectItem > 0 && state.hasItem(detectItem))
		{
			return true;
		}
		if (detectSkill != null && state.level(detectSkill) >= detectLevel)
		{
			return true;
		}
		if (detectQuest != null && state.finishedQuests.contains(detectQuest))
		{
			return true;
		}
		// Arrival at the destination completes a travel step.
		return false;
	}

	boolean hasAutoDetect()
	{
		return detectItem > 0 || detectSkill != null || detectQuest != null;
	}

	static Builder b(String text)
	{
		return new Builder(text);
	}

	static final class Builder
	{
		private final String text;
		private int[] highlightItems = new int[0];
		private String highlightNpc;
		private String highlightObject;
		private WorldPoint destination;
		private String destinationName;
		private int detectItem;
		private Skill detectSkill;
		private int detectLevel;
		private Quest detectQuest;
		private int freeSlotsNeeded;
		private String processAction;
		private String targetLabel;
		private long targetGoal;
		private int targetVarbit = -1;
		private int targetItem;
		private Skill targetSkill;
		private boolean targetCoins;
		private int supplyItem;
		private int supplyQty;
		private String supplyName;
		private String obtainText;
		private int altItem;
		private String altName;

		private Builder(String text)
		{
			this.text = text;
		}

		Builder items(int... itemIds)
		{
			this.highlightItems = itemIds;
			return this;
		}

		Builder npc(String name)
		{
			this.highlightNpc = name;
			return this;
		}

		Builder object(String name)
		{
			this.highlightObject = name;
			return this;
		}

		/** Destination for "Bring me there" (hint arrow + world map marker). */
		Builder at(int x, int y, String name)
		{
			this.destination = new WorldPoint(x, y, 0);
			this.destinationName = name;
			return this;
		}

		Builder doneWhenItem(int itemId)
		{
			this.detectItem = itemId;
			return this;
		}

		Builder doneWhenLevel(Skill skill, int level)
		{
			this.detectSkill = skill;
			this.detectLevel = level;
			return this;
		}

		Builder doneWhenQuest(Quest quest)
		{
			this.detectQuest = quest;
			return this;
		}

		/**
		 * This step's method needs this many free inventory slots; the
		 * juggling advisor (inside the guide only) works out the exact
		 * drop/process/pick-up sequence from the live inventory.
		 */
		Builder needsSlots(int freeSlots, String processAction)
		{
			this.freeSlotsNeeded = freeSlots;
			this.processAction = processAction;
			return this;
		}

		/** Live target from a varbit (points currencies the client exposes). */
		Builder targetVarbit(String label, int varbit, long goal)
		{
			this.targetLabel = label;
			this.targetVarbit = varbit;
			this.targetGoal = goal;
			return this;
		}

		/** Live target from an inventory stack (marks, nuggets, pearls). */
		Builder targetItem(String label, int itemId, long goal)
		{
			this.targetLabel = label;
			this.targetItem = itemId;
			this.targetGoal = goal;
			return this;
		}

		/** Live target from a skill level. */
		Builder targetLevel(Skill skill, int level)
		{
			this.targetLabel = skill.getName() + " level";
			this.targetSkill = skill;
			this.targetGoal = level;
			return this;
		}

		/** Live target from the carried coin stack. */
		Builder targetCoins(long goal)
		{
			this.targetLabel = "Coins carried";
			this.targetCoins = true;
			this.targetGoal = goal;
			return this;
		}

		/**
		 * This step uses qty of an item. If the live inventory is short,
		 * the guide inserts an exact "get N more" step using obtainText
		 * before it; if the alternative item is owned, it says to use
		 * that instead.
		 */
		Builder needsSupply(int itemId, int qty, String name, String obtainText)
		{
			this.supplyItem = itemId;
			this.supplyQty = qty;
			this.supplyName = name;
			this.obtainText = obtainText;
			return this;
		}

		Builder altSupply(int itemId, String name)
		{
			this.altItem = itemId;
			this.altName = name;
			return this;
		}

		GuideStep build()
		{
			return new GuideStep(this);
		}
	}
}
