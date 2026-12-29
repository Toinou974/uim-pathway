package com.uimpathway;

/**
 * UIM repeatables worth factoring into advice: birdhouse runs and herb
 * patches. (No kingdom/Miscellania — useless on an Ultimate Ironman.)
 * Timers start when the player empties a birdhouse or harvests a herb
 * patch, detected from menu clicks; state persists per account profile.
 */
final class Repeatables
{
	static final long BIRDHOUSE_MS = 50L * 60_000L;
	/** Herb patches: four 20-minute growth stages. */
	static final long HERB_PATCH_MS = 80L * 60_000L;

	long lastBirdhouseMs;
	long lastHerbHarvestMs;

	boolean birdhousesReady(long nowMs)
	{
		return lastBirdhouseMs > 0 && nowMs - lastBirdhouseMs >= BIRDHOUSE_MS;
	}

	boolean herbPatchesReady(long nowMs)
	{
		return lastHerbHarvestMs > 0 && nowMs - lastHerbHarvestMs >= HERB_PATCH_MS;
	}

	long birdhouseReadyInMinutes(long nowMs)
	{
		if (lastBirdhouseMs <= 0)
		{
			return -1;
		}
		return Math.max(0, (BIRDHOUSE_MS - (nowMs - lastBirdhouseMs)) / 60_000L);
	}

	long herbReadyInMinutes(long nowMs)
	{
		if (lastHerbHarvestMs <= 0)
		{
			return -1;
		}
		return Math.max(0, (HERB_PATCH_MS - (nowMs - lastHerbHarvestMs)) / 60_000L);
	}

	String statusLine(long nowMs)
	{
		StringBuilder sb = new StringBuilder();
		if (lastBirdhouseMs > 0)
		{
			sb.append(birdhousesReady(nowMs)
				? "Birdhouses ready"
				: "Birdhouses in " + birdhouseReadyInMinutes(nowMs) + "m");
		}
		if (lastHerbHarvestMs > 0)
		{
			if (sb.length() > 0)
			{
				sb.append(" · ");
			}
			sb.append(herbPatchesReady(nowMs)
				? "Herb patches ready"
				: "Herb patches in " + herbReadyInMinutes(nowMs) + "m");
		}
		return sb.length() == 0 ? null : sb.toString();
	}
}
