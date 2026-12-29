package com.uimpathway;

import java.util.List;
import net.runelite.api.Experience;
import net.runelite.api.ItemID;
import net.runelite.api.Quest;
import net.runelite.api.Skill;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class Advisor28Test
{
	@Test
	public void freshUimGetsLootingBag()
	{
		AccountState fresh = new AccountState();
		List<Engine.Eval> evals = Engine.evaluateAll(UpgradeData.UPGRADES, fresh);
		Advisor28.Answer answer = Advisor28.recommend(UpgradeData.UPGRADES, evals, fresh);
		assertNotNull(answer);
		assertEquals("looting-bag", answer.eval.upgrade.id);
		assertFalse(answer.why.isEmpty());
	}

	@Test
	public void midGameGetsSaneNextUpgrade()
	{
		AccountState state = new AccountState();
		// Early storage/transport done, mid stats.
		state.items.add(ItemID.LOOTING_BAG);
		state.items.add(ItemID.RUNE_POUCH);
		state.items.add(ItemID.SEED_BOX);
		state.finishedQuests.add(Quest.TREE_GNOME_VILLAGE);
		state.finishedQuests.add(Quest.BONE_VOYAGE);
		state.varbits.put(net.runelite.api.gameval.VarbitID.FAIRYRING_PERMISSION, 1);
		state.varbits.put(net.runelite.api.gameval.VarbitID.FARMING_BLOCKWEEDS, 1);
		for (Skill skill : Skill.values())
		{
			if (!"OVERALL".equals(skill.name()))
			{
				state.xp.put(skill, Experience.getXpForLevel(50));
			}
		}
		state.totalLevel = 1150;
		List<Engine.Eval> evals = Engine.evaluateAll(UpgradeData.UPGRADES, state);
		Advisor28.Answer answer = Advisor28.recommend(UpgradeData.UPGRADES, evals, state);
		assertNotNull(answer);
		assertFalse(answer.eval.unlocked);
		// Never recommend endgame gear to a mid-game account.
		assertTrue("recommended " + answer.eval.upgrade.id,
			answer.eval.index < UpgradeData.UPGRADES.size() - 15);
	}

	@Test
	public void readyRepeatableWins()
	{
		AccountState state = new AccountState();
		state.items.add(ItemID.LOOTING_BAG);
		List<Engine.Eval> evals = Engine.evaluateAll(UpgradeData.UPGRADES, state);
		Repeatables repeatables = new Repeatables();
		long now = 10_000_000_000L;
		repeatables.lastBirdhouseMs = now - Repeatables.BIRDHOUSE_MS - 1;
		Advisor28.Answer answer = Advisor28.recommend(UpgradeData.UPGRADES, evals, state,
			repeatables, now);
		assertEquals("Birdhouse run", answer.headline);

		repeatables.lastBirdhouseMs = now;
		repeatables.lastHerbHarvestMs = now - Repeatables.HERB_PATCH_MS - 1;
		answer = Advisor28.recommend(UpgradeData.UPGRADES, evals, state, repeatables, now);
		assertEquals("Herb run", answer.headline);
	}

	@Test
	public void noPatronisingFiller()
	{
		for (Upgrade u : UpgradeData.UPGRADES)
		{
			String text = (u.why + " " + u.how).toLowerCase();
			assertFalse(u.id, text.contains("no banking"));
			assertFalse(u.id, text.contains("miscellania"));
			assertFalse(u.id, text.contains("kingdom management"));
		}
	}
}
