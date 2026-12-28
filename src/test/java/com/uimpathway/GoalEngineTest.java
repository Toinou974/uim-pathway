package com.uimpathway;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.util.List;
import net.runelite.api.Experience;
import net.runelite.api.Quest;
import net.runelite.api.Skill;
import net.runelite.api.gameval.VarbitID;
import org.junit.Test;

public class GoalEngineTest
{
	@Test
	public void pathwayHas190GoalsInAuditedOrder()
	{
		assertEquals(190, PathwayData.GOALS.size());
		int ardougneHard = -1;
		int bloodMoon = -1;
		for (int i = 0; i < PathwayData.GOALS.size(); i++)
		{
			if (PathwayData.GOALS.get(i).id == 132)
			{
				ardougneHard = i + 1;
			}
			if (PathwayData.GOALS.get(i).id == 126)
			{
				bloodMoon = i + 1;
			}
		}
		assertTrue("Ardougne Hard before Blood Moon Rises", ardougneHard < bloodMoon);
		assertEquals(92, ardougneHard);
		assertEquals(127, bloodMoon);
	}

	@Test
	public void skillGoalProgressAndCompletion()
	{
		AccountSnapshot snap = new AccountSnapshot();
		snap.xp.put(Skill.AGILITY, Experience.getXpForLevel(53));
		PathwayGoal goal = PathwayGoal.builder(45, "56 Agility for Regicide")
			.targets(PathwayGoal.Target.of(Skill.AGILITY, 56, 17000)).build();
		GoalEngine.Evaluation e = GoalEngine.evaluate(goal, 45, snap);
		assertFalse(e.complete);
		assertTrue(e.progress.contains("53/56"));
		assertTrue(e.xpRemaining > 0);

		snap.xp.put(Skill.AGILITY, Experience.getXpForLevel(56));
		assertTrue(GoalEngine.evaluate(goal, 45, snap).complete);
	}

	@Test
	public void questDiaryAndManualDetection()
	{
		AccountSnapshot snap = new AccountSnapshot();
		PathwayGoal quest = PathwayGoal.builder(2, "The Feud").quests(Quest.THE_FEUD).build();
		assertFalse(GoalEngine.evaluate(quest, 2, snap).complete);
		snap.finishedQuests.add(Quest.THE_FEUD);
		assertTrue(GoalEngine.evaluate(quest, 2, snap).complete);

		PathwayGoal diary = PathwayGoal.builder(132, "Ardougne Medium to Hard")
			.diary(VarbitID.ARDOUGNE_DIARY_HARD_COMPLETE).build();
		assertFalse(GoalEngine.evaluate(diary, 92, snap).complete);
		snap.completedDiaryVarbits.add(VarbitID.ARDOUGNE_DIARY_HARD_COMPLETE);
		assertTrue(GoalEngine.evaluate(diary, 92, snap).complete);

		PathwayGoal manual = PathwayGoal.builder(15, "Earn 500k GP from houses").manual().build();
		assertFalse(GoalEngine.evaluate(manual, 15, snap).complete);
		snap.manualTicks.add(15);
		assertTrue(GoalEngine.evaluate(manual, 15, snap).complete);
	}

	@Test
	public void currentGoalIsFirstIncomplete()
	{
		AccountSnapshot snap = new AccountSnapshot();
		snap.manualTicks.add(1);
		List<GoalEngine.Evaluation> evals = GoalEngine.evaluateAll(PathwayData.GOALS, snap);
		GoalEngine.Evaluation current = GoalEngine.currentGoal(evals);
		assertNotNull(current);
		assertEquals(2, current.goal.id);
	}
}
