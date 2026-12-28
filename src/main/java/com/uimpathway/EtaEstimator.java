package com.uimpathway;

import java.util.EnumMap;
import java.util.Map;
import net.runelite.api.Skill;

/**
 * ETA from the very first second, updated constantly.
 *
 * The rate starts from the player's saved XP/hour for the skill (previous
 * sessions) or the goal's typical rate from the pathway data, then blends
 * towards the live rolling session rate as XP comes in. Displayed rate is
 * smoothed so the ETA does not jitter. Active time pauses over breaks:
 * gaps between XP drops longer than two minutes only count two minutes.
 */
final class EtaEstimator
{
	private static final long MAX_GAP_MS = 120_000L;
	private static final long BLEND_XP = 20_000L;

	static final class SkillRate
	{
		int lastXp = -1;
		long lastGainAt;
		long sessionXp;
		long activeMs;
		double seedRate;
		double displayedRate;
		String basis = "typical rate";

		double liveRate()
		{
			if (sessionXp <= 0 || activeMs < 30_000L)
			{
				return 0;
			}
			return sessionXp * 3_600_000.0 / activeMs;
		}

		double targetRate()
		{
			double live = liveRate();
			if (live <= 0)
			{
				return seedRate;
			}
			double weight = Math.min(1.0, sessionXp / (double) BLEND_XP);
			return seedRate * (1.0 - weight) + live * weight;
		}
	}

	private final Map<Skill, SkillRate> rates = new EnumMap<>(Skill.class);

	/** Seed a skill's starting rate. Saved rate (previous sessions) wins over typical. */
	void seed(Skill skill, double typicalRate, double savedRate)
	{
		SkillRate r = rates.computeIfAbsent(skill, s -> new SkillRate());
		if (savedRate > 0)
		{
			r.seedRate = savedRate;
			r.basis = "your saved rate";
		}
		else if (typicalRate > 0)
		{
			r.seedRate = typicalRate;
			r.basis = "typical rate";
		}
		if (r.displayedRate <= 0)
		{
			r.displayedRate = r.seedRate;
		}
	}

	void onXp(Skill skill, int totalXp, long nowMs)
	{
		SkillRate r = rates.computeIfAbsent(skill, s -> new SkillRate());
		if (r.lastXp < 0)
		{
			r.lastXp = totalXp;
			r.lastGainAt = nowMs;
			return;
		}
		int delta = totalXp - r.lastXp;
		if (delta <= 0)
		{
			return;
		}
		long gap = Math.max(0L, nowMs - r.lastGainAt);
		// First gain of the session starts the active clock; later gaps count
		// in full up to the break cap.
		if (r.sessionXp > 0)
		{
			r.activeMs += Math.min(gap, MAX_GAP_MS);
		}
		r.sessionXp += delta;
		r.lastXp = totalXp;
		r.lastGainAt = nowMs;
		if (r.liveRate() > 0)
		{
			r.basis = r.sessionXp >= BLEND_XP ? "your session rate" : "blending to your session rate";
		}
	}

	/** Smoothed current rate for a skill; call regularly (every game tick is fine). */
	double rate(Skill skill)
	{
		SkillRate r = rates.get(skill);
		if (r == null || r.seedRate <= 0)
		{
			return 0;
		}
		double target = r.targetRate();
		if (r.displayedRate <= 0)
		{
			r.displayedRate = target;
		}
		else
		{
			r.displayedRate += (target - r.displayedRate) * 0.15;
		}
		return r.displayedRate;
	}

	String basis(Skill skill)
	{
		SkillRate r = rates.get(skill);
		return r == null ? "typical rate" : r.basis;
	}

	long sessionXp(Skill skill)
	{
		SkillRate r = rates.get(skill);
		return r == null ? 0 : r.sessionXp;
	}

	double liveRate(Skill skill)
	{
		SkillRate r = rates.get(skill);
		return r == null ? 0 : r.liveRate();
	}

	void resetSession()
	{
		rates.clear();
	}

	/** "~2h 30m at 18.6k XP/h", or null when no sensible rate exists. */
	static String formatEta(long xpRemaining, double xpPerHour)
	{
		if (xpRemaining <= 0 || xpPerHour <= 0)
		{
			return null;
		}
		double hours = xpRemaining / xpPerHour;
		long totalMinutes = Math.max(1L, Math.round(hours * 60.0));
		String time;
		if (totalMinutes >= 60)
		{
			time = (totalMinutes / 60) + "h " + String.format("%02dm", totalMinutes % 60);
		}
		else
		{
			time = totalMinutes + "m";
		}
		return "~" + time + " at " + formatRate(xpPerHour) + " XP/h";
	}

	static String formatRate(double xpPerHour)
	{
		if (xpPerHour >= 1000)
		{
			return String.format("%.1fk", xpPerHour / 1000.0);
		}
		return String.valueOf(Math.round(xpPerHour));
	}
}
