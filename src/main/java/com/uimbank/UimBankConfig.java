package com.uimbank;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup(UimBankConfig.GROUP)
public interface UimBankConfig extends Config
{
	String GROUP = "uim-bank";

	@ConfigItem(
		keyName = "showChestButton",
		name = "Show chest button",
		description = "Show the chest button on screen that opens your bank window. Drag it to move it."
	)
	default boolean showChestButton()
	{
		return true;
	}

	@ConfigItem(
		keyName = "buttonX",
		name = "Chest button X",
		description = "Saved chest button position",
		hidden = true
	)
	default int buttonX()
	{
		return 8;
	}

	@ConfigItem(
		keyName = "buttonY",
		name = "Chest button Y",
		description = "Saved chest button position",
		hidden = true
	)
	default int buttonY()
	{
		return 320;
	}

	@ConfigItem(
		keyName = "windowX",
		name = "Bank window X",
		description = "Saved bank window position",
		hidden = true
	)
	default int windowX()
	{
		return -1;
	}

	@ConfigItem(
		keyName = "windowY",
		name = "Bank window Y",
		description = "Saved bank window position",
		hidden = true
	)
	default int windowY()
	{
		return -1;
	}
}
