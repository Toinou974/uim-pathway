package com.uimpathway;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.runelite.api.Experience;
import net.runelite.api.ItemID;
import net.runelite.api.Skill;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class CounterAndJuggleTest
{
	private static Upgrade byId(String id)
	{
		for (Upgrade u : UpgradeData.UPGRADES)
		{
			if (u.id.equals(id))
			{
				return u;
			}
		}
		throw new AssertionError(id);
	}

	@Test
	public void xpCounterSeedsEtaImmediately()
	{
		Upgrade goal = Upgrade.b("test-agility", "56 Agility", Upgrade.Category.SKILLING)
			.xpUnits(Skill.AGILITY, 56, 17_000, 240, "laps").build();
		AccountState state = new AccountState();
		state.xp.put(Skill.AGILITY, Experience.getXpForLevel(53));
		GoalCounter counter = new GoalCounter();
		counter.setGoal(goal, 0, 0);
		String progress = counter.progressLine(state, null);
		assertTrue(progress, progress.contains("laps left"));
		String eta = counter.etaLine(state, 0);
		assertNotNull("ETA must show from the first second", eta);
		assertTrue(eta, eta.contains("XP/h"));
		assertTrue(eta, eta.contains("laps/h"));
	}

	@Test
	public void gpCounterTracksDeltaAndEta()
	{
		Upgrade goal = byId("first-gp-stack");
		AccountState state = new AccountState();
		state.coins = 100_000;
		GoalCounter counter = new GoalCounter();
		counter.setGoal(goal, 0, 0);
		counter.onCoins(100_000, 0);
		counter.onCoins(150_000, 60_000);
		state.coins = 150_000;
		assertEquals(50_000, counter.sessionCoinsDelta());
		assertTrue(counter.progressLine(state, null).contains("500,000"));
		assertNotNull(counter.etaLine(state, 60_000));
	}

	@Test
	public void kcAndDropCounter()
	{
		Upgrade goal = byId("dragon-warhammer");
		GoalCounter counter = new GoalCounter();
		counter.setGoal(goal, 0, 0);
		assertTrue(counter.onKill("Lizardman shaman", 0));
		assertTrue(counter.onKill("lizardman shaman", 60_000));
		assertFalse(counter.onKill("Goblin", 120_000));
		assertEquals(2, counter.sessionKc());
		assertEquals(2, counter.dryKc());
		assertTrue(counter.onItem(ItemID.DRAGON_WARHAMMER));
		assertTrue(counter.isDropSeen());
		assertEquals(0, counter.dryKc());
	}

	@Test
	public void juggleSlotMath()
	{
		// Antoine's example shape: full inventory, potion making needs slots.
		Map<Integer, Integer> inventory = new HashMap<>();
		inventory.put(1, 5);   // grimy herbs x5 (one stack)
		inventory.put(2, 14);  // vials of water stack
		inventory.put(3, 1);   // looting bag (protected)
		Map<Integer, String> names = new HashMap<>();
		names.put(1, "Grimy ranarr weed");
		names.put(2, "Vial of water");
		names.put(3, "Looting bag");
		Set<Integer> protectedIds = new HashSet<>();
		protectedIds.add(3);

		// Needs 2 free, has 0: drop 2 stacks (largest first), process, re-pick.
		JuggleAdvisor.Plan plan = JuggleAdvisor.plan(inventory, 0, 2,
			"make the potions", protectedIds, names);
		assertTrue(plan.needed);
		assertEquals(2, plan.slotsFreed);
		assertEquals(2, plan.dropItemIds.size());
		assertFalse(plan.dropItemIds.contains(3));
		String all = String.join("\n", plan.instructions);
		assertTrue(all, all.contains("Drop 14 × Vial of water"));
		assertTrue(all, all.contains("Drop 5 × Grimy ranarr weed"));
		assertTrue(all, all.contains("Now make the potions."));
		assertTrue(all, all.contains("Pick back up"));
		assertTrue(all, all.contains("55 seconds"));

		// Enough free slots: no juggling.
		plan = JuggleAdvisor.plan(inventory, 6, 2, "make the potions",
			protectedIds, names);
		assertFalse(plan.needed);

		// Everything protected: honest shortfall, no fake plan.
		Set<Integer> allProtected = new HashSet<>(inventory.keySet());
		plan = JuggleAdvisor.plan(inventory, 0, 2, "make the potions",
			allProtected, names);
		assertTrue(plan.needed);
		assertEquals(0, plan.slotsFreed);
		assertTrue(String.join("\n", plan.instructions).contains("still need 2"));
	}

	@Test
	public void deathRiskSplit()
	{
		Map<Integer, Long> values = new HashMap<>();
		values.put(1, 1_000_000L);
		values.put(2, 500_000L);
		values.put(3, 100_000L);
		values.put(4, 50_000L);
		values.put(5, 10_000L);
		DeathTracker.AtRisk risk = DeathTracker.atRisk(values, 3);
		assertEquals(3, risk.keptItemIds.size());
		assertEquals(2, risk.lostItemIds.size());
		assertEquals(60_000L, risk.lostValue);
		// Protect Item keeps four.
		risk = DeathTracker.atRisk(values, 4);
		assertEquals(1, risk.lostItemIds.size());
		assertEquals(10_000L, risk.lostValue);
	}
}
