package com.uimpathway;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup("uim-pathway")
public interface UimPathwayConfig extends Config
{
	@ConfigItem(
		keyName = "showOverlay",
		name = "Show current goal overlay",
		description = "Show the current pathway goal on screen"
	)
	default boolean showOverlay()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showProgress",
		name = "Show progress in overlay",
		description = "Show live progress toward the current goal in the overlay"
	)
	default boolean showProgress()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showEta",
		name = "Show ETA in overlay",
		description = "Show the estimated time to finish the current goal, from your XP/hour"
	)
	default boolean showEta()
	{
		return true;
	}
}
