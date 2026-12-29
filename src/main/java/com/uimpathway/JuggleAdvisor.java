package com.uimpathway;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Inventory juggling advisor. Shown ONLY inside a goal's "?" guide, on
 * demand — never as a popup. Given the live inventory, the free slots a
 * method needs and the action to perform, it generates the exact ordered
 * sequence: drop these stacks at your feet, do the action, pick them back
 * up before they despawn.
 *
 * Slot math: dropping a whole stack frees exactly one slot, however large
 * the stack. Protected items (tools, the items being processed, valuables
 * the caller marks) are never chosen. Largest unprotected stacks go first
 * so the fewest stacks are dropped.
 */
final class JuggleAdvisor
{
	/** Dropped items become visible to others after ~1 minute; be back before. */
	static final int SAFE_REPICK_SECONDS = 55;

	static final class Plan
	{
		final boolean needed;
		final List<String> instructions;
		final List<Integer> dropItemIds;
		final int slotsFreed;

		Plan(boolean needed, List<String> instructions, List<Integer> dropItemIds, int slotsFreed)
		{
			this.needed = needed;
			this.instructions = instructions;
			this.dropItemIds = dropItemIds;
			this.slotsFreed = slotsFreed;
		}
	}

	private JuggleAdvisor()
	{
	}

	/**
	 * @param inventory      item id -> quantity currently carried (one entry
	 *                       per occupied slot/stack)
	 * @param freeSlots      currently free inventory slots
	 * @param neededFree     free slots the method requires
	 * @param processAction  what to do once slots are free, e.g. "make the potion"
	 * @param protectedIds   item ids that must not be dropped
	 * @param itemNames      item id -> display name
	 */
	static Plan plan(Map<Integer, Integer> inventory, int freeSlots, int neededFree,
		String processAction, Set<Integer> protectedIds, Map<Integer, String> itemNames)
	{
		if (neededFree <= 0 || freeSlots >= neededFree)
		{
			return new Plan(false, new ArrayList<>(), new ArrayList<>(), 0);
		}
		int toFree = neededFree - freeSlots;

		List<Map.Entry<Integer, Integer>> candidates = new ArrayList<>();
		for (Map.Entry<Integer, Integer> entry : inventory.entrySet())
		{
			if (!protectedIds.contains(entry.getKey()) && entry.getValue() > 0)
			{
				candidates.add(entry);
			}
		}
		// Largest stacks first: fewest drops, and the count reads naturally
		// ("drop 5 herbs") for the common process-the-stack case.
		candidates.sort(Comparator
			.<Map.Entry<Integer, Integer>>comparingInt(Map.Entry::getValue).reversed());

		List<String> instructions = new ArrayList<>();
		List<Integer> dropIds = new ArrayList<>();
		int freed = 0;
		for (Map.Entry<Integer, Integer> entry : candidates)
		{
			if (freed >= toFree)
			{
				break;
			}
			String name = itemNames.getOrDefault(entry.getKey(), "item " + entry.getKey());
			instructions.add("Drop " + entry.getValue() + " × " + name + " at your feet.");
			dropIds.add(entry.getKey());
			freed++;
		}

		if (freed < toFree)
		{
			instructions.add("You still need " + (toFree - freed)
				+ " more free slot" + (toFree - freed == 1 ? "" : "s")
				+ " — everything else you carry is protected for this method. "
				+ "Store or use something first.");
			return new Plan(true, instructions, dropIds, freed);
		}

		instructions.add("Now " + processAction + ".");
		StringBuilder pickUp = new StringBuilder("Pick back up: ");
		for (int i = 0; i < dropIds.size(); i++)
		{
			if (i > 0)
			{
				pickUp.append(", ");
			}
			pickUp.append(itemNames.getOrDefault(dropIds.get(i), "item " + dropIds.get(i)));
		}
		pickUp.append(". Do it within ").append(SAFE_REPICK_SECONDS)
			.append(" seconds — dropped items show to other players after a minute and despawn after that.");
		instructions.add(pickUp.toString());
		return new Plan(true, instructions, dropIds, freed);
	}
}
