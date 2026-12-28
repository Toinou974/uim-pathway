package com.uimpathway;

import java.util.EnumMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.runelite.api.Experience;
import net.runelite.api.Quest;
import net.runelite.api.Skill;

/** Plain snapshot of the live account state the goal engine needs. */
final class AccountSnapshot
{
	final Map<Skill, Integer> xp = new EnumMap<>(Skill.class);
	final Set<Quest> finishedQuests = new HashSet<>();
	final Set<Integer> completedDiaryVarbits = new HashSet<>();
	final Set<Integer> manualTicks = new HashSet<>();
	int totalLevel;
	int questPoints;
	boolean loggedIn;

	int level(Skill skill)
	{
		return Experience.getLevelForXp(xp.getOrDefault(skill, 0));
	}

	int xp(Skill skill)
	{
		return xp.getOrDefault(skill, 0);
	}
}
