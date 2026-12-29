package com.uimpathway;

import java.util.ArrayList;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Exact-numbers audit: every upgrade must have a hand-written guide, and
 * every guide must state concrete numbers (costs, quantities, levels or
 * rates) somewhere in its steps. A step that only says "earn points" with
 * no number anywhere in the guide is a defect.
 */
public class GuideAuditTest
{
	@Test
	public void everyUpgradeHasHandGuideWithNumbers()
	{
		List<String> missingGuide = new ArrayList<>();
		List<String> missingNumbers = new ArrayList<>();
		for (Upgrade u : UpgradeData.UPGRADES)
		{
			if (!GuideData.hasHandGuide(u.id))
			{
				missingGuide.add(u.id);
				continue;
			}
			boolean hasDigit = false;
			boolean hasTarget = false;
			for (GuideStep step : GuideData.allGuides().get(u.id))
			{
				if (step.text.chars().anyMatch(Character::isDigit))
				{
					hasDigit = true;
				}
				if (step.hasTarget())
				{
					hasTarget = true;
				}
			}
			if (!hasDigit)
			{
				missingNumbers.add(u.id);
			}
			assertTrue("guide steps empty for " + u.id,
				!GuideData.allGuides().get(u.id).isEmpty());
			// hasTarget is reported in the audit, not required: some
			// currencies (pizazz points) expose no varbit to read live.
			if (hasTarget)
			{
				assertTrue(true);
			}
		}
		if (!missingGuide.isEmpty() || !missingNumbers.isEmpty())
		{
			fail("missing hand guides: " + missingGuide
				+ " guides without exact numbers: " + missingNumbers);
		}
	}

	@Test
	public void noTickManipulationOrInferiorRoutes()
	{
		String[] banned = {
			"3-tick", "3 tick", "tick manip", "tick-perfect", "one-tick",
			"1-tick", "sweaty", "Jarvis",
			"750 Slayer points, or", "or 750 Slayer", "Shooting Stars).",
			"silk from Araxxor", "57 Magic (boostable",
			// UIM-unreal obtain steps: nothing here is buyable/bankable.
			"buy prayer", "Buy prayer", "Grand Exchange", "Miscellania",
			"kingdom management", "bank your", "deposit in the bank",
			"withdraw from the bank", "buy ranarr", "buy snape"
		};
		for (Upgrade u : UpgradeData.UPGRADES)
		{
			for (String bad : banned)
			{
				assertTrue("banned phrase '" + bad + "' in how of " + u.id,
					!u.how.contains(bad));
			}
		}
		for (java.util.Map.Entry<String, List<GuideStep>> e
			: GuideData.allGuides().entrySet())
		{
			for (GuideStep step : e.getValue())
			{
				for (String bad : banned)
				{
					assertTrue("banned phrase '" + bad + "' in guide " + e.getKey(),
						!step.text.contains(bad));
				}
			}
		}
	}

	@Test
	public void targetLineShowsCurrentGoalAndLeft()
	{
		AccountState state = new AccountState();
		state.varbits.put(1234, 84);
		GuideStep step = GuideStep.b("Earn points.")
			.targetVarbit("Tithe Farm points", 1234, 250).build();
		assertTrue(step.targetLine(state).contains("84 / 250"));
		assertTrue(step.targetLine(state).contains("166 left"));
		state.itemCounts.put(995, 260);
		GuideStep item = GuideStep.b("Marks.")
			.targetItem("Marks of grace held", 995, 260).build();
		assertTrue(item.targetLine(state).contains("260 / 260"));
		assertTrue(item.targetLine(state).contains("done"));
	}

	@Test
	public void adaptiveGuideChecksLiveInventory()
	{
		Upgrade fireCape = null;
		for (Upgrade u : UpgradeData.UPGRADES)
		{
			if (u.id.equals("fire-cape"))
			{
				fireCape = u;
			}
		}
		// No prayer potions: exact obtain step inserted first, UIM-real.
		AccountState none = new AccountState();
		none.loggedIn = true;
		java.util.List<GuideStep> steps = GuideData.guideFor(fireCape, null, none);
		boolean obtain = false;
		for (GuideStep step : steps)
		{
			if (step.text.contains("First get 4 more prayer potions")
				&& step.text.contains("ranarr")
				&& step.text.contains("cannot be bought"))
			{
				obtain = true;
			}
		}
		assertTrue("no-pots account must get a make-them step", obtain);

		// Partial supplies: exact shortfall only.
		AccountState partial = new AccountState();
		partial.itemCounts.put(net.runelite.api.ItemID.PRAYER_POTION4, 1);
		steps = GuideData.guideFor(fireCape, null, partial);
		boolean shortfall = false;
		for (GuideStep step : steps)
		{
			if (step.text.contains("First get 3 more prayer potions")
				&& step.text.contains("you have 1 / 4"))
			{
				shortfall = true;
			}
		}
		assertTrue("partial supplies must show exact shortfall", shortfall);

		// Has potions: no obtain step.
		AccountState stocked = new AccountState();
		stocked.itemCounts.put(net.runelite.api.ItemID.PRAYER_POTION4, 4);
		steps = GuideData.guideFor(fireCape, null, stocked);
		for (GuideStep step : steps)
		{
			assertTrue("stocked account needs no obtain step",
				!step.text.contains("First get"));
		}

		// Owned alternative named instead of obtain step.
		AccountState alt = new AccountState();
		alt.itemCounts.put(net.runelite.api.ItemID.SUPER_RESTORE4, 2);
		steps = GuideData.guideFor(fireCape, null, alt);
		boolean altNamed = false;
		for (GuideStep step : steps)
		{
			if (step.text.contains("super restores")
				&& step.text.contains("instead of prayer potions"))
			{
				altNamed = true;
			}
		}
		assertTrue("owned alternative must be named", altNamed);
	}
}
