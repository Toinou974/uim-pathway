package com.uimpathway;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.runelite.api.Experience;
import net.runelite.api.ItemID;
import net.runelite.api.Quest;
import net.runelite.api.Skill;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class UpgradeGraphTest
{
	@Test
	public void graphIntegrity()
	{
		List<Upgrade> upgrades = UpgradeData.UPGRADES;
		assertTrue("expected a big-upgrade list, got " + upgrades.size(),
			upgrades.size() >= 90);
		Set<String> ids = new HashSet<>();
		Map<String, Integer> index = new HashMap<>();
		for (int i = 0; i < upgrades.size(); i++)
		{
			Upgrade u = upgrades.get(i);
			assertTrue("duplicate id " + u.id, ids.add(u.id));
			index.put(u.id, i);
			assertFalse(u.title.isEmpty());
			assertFalse("why missing for " + u.id, u.why.isEmpty());
			assertFalse("how missing for " + u.id, u.how.isEmpty());
			assertTrue(u.value >= 1 && u.value <= 10);
			assertTrue(u.estHours > 0);
		}
		for (Upgrade u : upgrades)
		{
			for (String req : u.upgradeReqs)
			{
				assertTrue("unknown prereq " + req + " for " + u.id, ids.contains(req));
				assertTrue("prereq " + req + " must come before " + u.id,
					index.get(req) < index.get(u.id));
			}
		}
	}

	@Test
	public void orderSanity()
	{
		Map<String, Integer> index = new HashMap<>();
		for (int i = 0; i < UpgradeData.UPGRADES.size(); i++)
		{
			index.put(UpgradeData.UPGRADES.get(i).id, i);
		}
		// Ardougne Hard is a mid-game diary, long before grandmaster content.
		assertTrue(index.get("ardougne-cloak-3") < index.get("song-of-the-elves"));
		assertTrue(index.get("looting-bag") < index.get("rune-pouch"));
		assertTrue(index.get("fairy-rings") < index.get("ardougne-cloak-2"));
		assertTrue(index.get("auto-weed") < index.get("seed-box"));
		assertTrue(index.get("seed-box") < index.get("herb-sack"));
		assertTrue(index.get("divine-rune-pouch") < index.get("bowfa-crystal"));
		assertTrue(index.get("dizanas-quiver") > index.get("infernal-cape"));
		assertEquals(UpgradeData.UPGRADES.size() - 1, (int) index.get("max-cape"));
	}

	@Test
	public void freshUimDetection()
	{
		AccountState fresh = new AccountState();
		List<Engine.Eval> evals = Engine.evaluateAll(UpgradeData.UPGRADES, fresh);
		assertEquals(0, Engine.unlockedCount(evals));
		assertEquals("looting-bag", Engine.frontier(evals).upgrade.id);
	}

	@Test
	public void autoDetectAndOverride()
	{
		AccountState state = new AccountState();
		state.items.add(ItemID.LOOTING_BAG);
		state.items.add(ItemID.RUNE_POUCH);
		state.finishedQuests.add(Quest.TREE_GNOME_VILLAGE);
		state.xp.put(Skill.PRAYER, Experience.getXpForLevel(43));
		List<Engine.Eval> evals = Engine.evaluateAll(UpgradeData.UPGRADES, state);
		assertTrue(byId(evals, "looting-bag").unlocked);
		assertTrue(byId(evals, "rune-pouch").unlocked);
		assertTrue(byId(evals, "spirit-trees").unlocked);
		assertTrue(byId(evals, "protection-prayers").unlocked);
		assertFalse(byId(evals, "seed-box").unlocked);

		// Manual toggle wins over detection in both directions.
		state.overrides.put("seed-box", true);
		state.overrides.put("rune-pouch", false);
		evals = Engine.evaluateAll(UpgradeData.UPGRADES, state);
		assertTrue(byId(evals, "seed-box").unlocked);
		assertFalse(byId(evals, "rune-pouch").unlocked);
	}

	@Test
	public void guideIntegrity()
	{
		int withCoords = 0;
		int withHighlights = 0;
		for (Upgrade u : UpgradeData.UPGRADES)
		{
			List<GuideStep> steps = GuideData.guideFor(u, null);
			assertFalse("no guide steps for " + u.id, steps.isEmpty());
			for (GuideStep step : steps)
			{
				assertFalse(step.text.isEmpty());
				if (step.destination != null)
				{
					withCoords++;
					assertNotNull("destination needs a name: " + u.id,
						step.destinationName);
					int x = step.destination.getX();
					int y = step.destination.getY();
					assertTrue("coords out of world for " + u.id,
						x >= 1000 && x <= 4000 && y >= 2000 && y <= 13000);
				}
				if (step.highlightNpc != null || step.highlightObject != null
					|| step.highlightItems.length > 0)
				{
					withHighlights++;
				}
			}
		}
		assertTrue("hand guides: " + GuideData.handGuideCount(),
			GuideData.handGuideCount() >= 60);
		assertTrue("steps with coordinates: " + withCoords, withCoords >= 40);
		assertTrue("steps with highlights: " + withHighlights, withHighlights >= 25);
	}

	static Engine.Eval byId(List<Engine.Eval> evals, String id)
	{
		for (Engine.Eval e : evals)
		{
			if (e.upgrade.id.equals(id))
			{
				return e;
			}
		}
		throw new AssertionError("no upgrade " + id);
	}
}
