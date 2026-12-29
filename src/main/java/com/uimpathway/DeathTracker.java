package com.uimpathway;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import net.runelite.api.coords.WorldPoint;

/**
 * Items-at-risk estimate and death-pile tracking.
 *
 * On death an Ultimate Ironman keeps their three most valuable items (four
 * with Protect Item) and drops the rest where they died. This computes that
 * split from live inventory/equipment values. It is an estimate: values are
 * GE/alch based, untradeables and container contents (looting bag, rune
 * pouch) follow their own rules, and Wilderness/PvP deaths differ. The UI
 * labels it as an estimate.
 */
final class DeathTracker
{
	static final class AtRisk
	{
		final List<Integer> keptItemIds;
		final List<Integer> lostItemIds;
		final long lostValue;

		AtRisk(List<Integer> kept, List<Integer> lost, long lostValue)
		{
			this.keptItemIds = kept;
			this.lostItemIds = lost;
			this.lostValue = lostValue;
		}
	}

	static final class DeathPile
	{
		final WorldPoint location;
		final List<Integer> itemIds;
		final long diedAtMs;

		DeathPile(WorldPoint location, List<Integer> itemIds, long diedAtMs)
		{
			this.location = location;
			this.itemIds = itemIds;
			this.diedAtMs = diedAtMs;
		}

		long ageMinutes(long nowMs)
		{
			return Math.max(0, (nowMs - diedAtMs) / 60_000L);
		}
	}

	private DeathPile lastPile;

	/**
	 * Split carried items into kept-on-death and lost.
	 *
	 * @param itemValues item id -> value of one item (quantity applied by caller
	 *                   for stacks via {@code stackValues})
	 * @param keepCount  3, or 4 with Protect Item active
	 */
	static AtRisk atRisk(Map<Integer, Long> stackValues, int keepCount)
	{
		List<Map.Entry<Integer, Long>> sorted = new ArrayList<>(stackValues.entrySet());
		sorted.sort(Comparator
			.<Map.Entry<Integer, Long>>comparingLong(Map.Entry::getValue).reversed());
		List<Integer> kept = new ArrayList<>();
		List<Integer> lost = new ArrayList<>();
		long lostValue = 0;
		for (int i = 0; i < sorted.size(); i++)
		{
			if (i < keepCount)
			{
				kept.add(sorted.get(i).getKey());
			}
			else
			{
				lost.add(sorted.get(i).getKey());
				lostValue += sorted.get(i).getValue();
			}
		}
		return new AtRisk(kept, lost, lostValue);
	}

	void recordDeath(WorldPoint location, List<Integer> lostItemIds, long nowMs)
	{
		lastPile = new DeathPile(location, new ArrayList<>(lostItemIds), nowMs);
	}

	DeathPile lastPile()
	{
		return lastPile;
	}

	void clearPile()
	{
		lastPile = null;
	}
}
