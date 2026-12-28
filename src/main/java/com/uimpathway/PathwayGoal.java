package com.uimpathway;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import net.runelite.api.Quest;
import net.runelite.api.Skill;

/**
 * One goal on the pathway. Completion is detected from live game state where
 * possible (skill targets, quests, diary varbits, quest points, total level);
 * everything else is a manual tick in the sidebar panel.
 */
final class PathwayGoal
{
	static final class Target
	{
		final Skill skill;
		final int level;
		final int typicalXpPerHour;

		private Target(Skill skill, int level, int typicalXpPerHour)
		{
			this.skill = skill;
			this.level = level;
			this.typicalXpPerHour = typicalXpPerHour;
		}

		static Target of(Skill skill, int level, int typicalXpPerHour)
		{
			return new Target(skill, level, typicalXpPerHour);
		}
	}

	static final class Req
	{
		final Skill skill;
		final int level;
		final Quest quest;

		private Req(Skill skill, int level, Quest quest)
		{
			this.skill = skill;
			this.level = level;
			this.quest = quest;
		}

		static Req skill(Skill skill, int level)
		{
			return new Req(skill, level, null);
		}

		static Req quest(Quest quest)
		{
			return new Req(null, 0, quest);
		}
	}

	final int id;
	final String title;
	final String why;
	final List<Target> targets;
	final List<Quest> quests;
	final int diaryVarbit;
	final int questPoints;
	final int totalLevel;
	final boolean manual;
	final List<Req> reqs;
	final List<String> smallSteps;

	private PathwayGoal(Builder b)
	{
		this.id = b.id;
		this.title = b.title;
		this.why = b.why;
		this.targets = Collections.unmodifiableList(new ArrayList<>(b.targets));
		this.quests = Collections.unmodifiableList(new ArrayList<>(b.quests));
		this.diaryVarbit = b.diaryVarbit;
		this.questPoints = b.questPoints;
		this.totalLevel = b.totalLevel;
		this.manual = b.manual;
		this.reqs = Collections.unmodifiableList(new ArrayList<>(b.reqs));
		this.smallSteps = Collections.unmodifiableList(new ArrayList<>(b.smallSteps));
	}

	/** True when completion cannot be read from game state and needs a manual tick. */
	boolean isManual()
	{
		return manual || (targets.isEmpty() && quests.isEmpty() && diaryVarbit < 0
			&& questPoints <= 0 && totalLevel <= 0);
	}

	static Builder builder(int id, String title)
	{
		return new Builder(id, title);
	}

	static final class Builder
	{
		private final int id;
		private final String title;
		private String why = "";
		private final List<Target> targets = new ArrayList<>();
		private final List<Quest> quests = new ArrayList<>();
		private int diaryVarbit = -1;
		private int questPoints;
		private int totalLevel;
		private boolean manual;
		private final List<Req> reqs = new ArrayList<>();
		private final List<String> smallSteps = new ArrayList<>();

		private Builder(int id, String title)
		{
			this.id = id;
			this.title = title;
		}

		Builder why(String why)
		{
			this.why = why;
			return this;
		}

		Builder targets(Target... targets)
		{
			this.targets.addAll(Arrays.asList(targets));
			return this;
		}

		Builder quests(Quest... quests)
		{
			this.quests.addAll(Arrays.asList(quests));
			return this;
		}

		Builder diary(int varbit)
		{
			this.diaryVarbit = varbit;
			return this;
		}

		Builder questPoints(int questPoints)
		{
			this.questPoints = questPoints;
			return this;
		}

		Builder totalLevel(int totalLevel)
		{
			this.totalLevel = totalLevel;
			return this;
		}

		Builder manual()
		{
			this.manual = true;
			return this;
		}

		Builder reqs(Req... reqs)
		{
			this.reqs.addAll(Arrays.asList(reqs));
			return this;
		}

		Builder small(String... steps)
		{
			this.smallSteps.addAll(Arrays.asList(steps));
			return this;
		}

		PathwayGoal build()
		{
			return new PathwayGoal(this);
		}
	}
}
