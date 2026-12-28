package com.uimpathway;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import net.runelite.api.Skill;
import org.junit.Test;

public class EtaEstimatorTest
{
	@Test
	public void etaAvailableFromTheStartFromSeedRate()
	{
		EtaEstimator eta = new EtaEstimator();
		eta.seed(Skill.AGILITY, 17000, 0);
		String text = EtaEstimator.formatEta(46592, eta.rate(Skill.AGILITY));
		assertNotNull(text);
		assertTrue(text, text.startsWith("~2h"));
		assertTrue(text, text.contains("17.0k XP/h"));
	}

	@Test
	public void savedRateWinsOverTypical()
	{
		EtaEstimator eta = new EtaEstimator();
		eta.seed(Skill.AGILITY, 17000, 18600);
		assertEquals(18600, eta.rate(Skill.AGILITY), 1.0);
		assertEquals("your saved rate", eta.basis(Skill.AGILITY));
	}

	@Test
	public void liveRateBlendsInAndBreaksPause()
	{
		EtaEstimator eta = new EtaEstimator();
		eta.seed(Skill.AGILITY, 17000, 0);
		long t = 1_000_000L;
		eta.onXp(Skill.AGILITY, 100_000, t);
		// Drops every minute: 10k XP over 30 active minutes = 20k/h,
		// then a 2h break, then one more drop.
		for (int i = 1; i <= 30; i++)
		{
			eta.onXp(Skill.AGILITY, 100_000 + i * 333, t + i * 60_000L);
		}
		eta.onXp(Skill.AGILITY, 110_230, t + 1_800_000L + 7_200_000L);
		double live = eta.liveRate(Skill.AGILITY);
		// Break counts only 2 minutes, so rate stays near 20k/h, not ~4k/h.
		assertTrue("live rate " + live, live > 15_000);
		double blended = eta.rate(Skill.AGILITY);
		assertTrue("blended " + blended, blended > 17_000 && blended < 21_000);
	}

	@Test
	public void formatEtaShort()
	{
		assertEquals("~45m at 20.0k XP/h", EtaEstimator.formatEta(15_000, 20_000));
	}
}
