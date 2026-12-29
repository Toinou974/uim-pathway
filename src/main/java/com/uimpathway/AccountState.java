package com.uimpathway;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.runelite.api.Experience;
import net.runelite.api.Quest;
import net.runelite.api.Skill;

/**
 * Plain snapshot of the live account state the engine and Advisor28 need.
 * Filled by the plugin from the client each tick; kept free of client
 * references so the logic is unit-testable on synthetic states.
 */
final class AccountState
{
	final Map<Skill, Integer> xp = new EnumMap<>(Skill.class);
	final Set<Quest> finishedQuests = new HashSet<>();
	/** Diary-complete varbit ids currently set. */
	final Set<Integer> diaryVarbits = new HashSet<>();
	/** Values of the specific unlock varbits the data references. */
	final Map<Integer, Integer> varbits = new HashMap<>();
	/** Item ids present in inventory, equipment or looting bag. */
	final Set<Integer> items = new HashSet<>();
	/** Live stack quantities in inventory + equipment (not latched). */
	final Map<Integer, Integer> itemCounts = new HashMap<>();
	/** Player toggle corrections: upgrade id -> owned. Wins over detection. */
	final Map<String, Boolean> overrides = new HashMap<>();
	int totalLevel;
	int questPoints;
	long coins;
	int freeSlots = 28;
	boolean loggedIn;

	int level(Skill skill)
	{
		return Experience.getLevelForXp(xp.getOrDefault(skill, 0));
	}

	int xp(Skill skill)
	{
		return xp.getOrDefault(skill, 0);
	}

	boolean hasItem(int itemId)
	{
		return items.contains(itemId);
	}
}
