package com.uimpathway;

import java.awt.Color;

/**
 * The one highlight colour system, used identically in the scene overlay,
 * the inventory/equipment overlay and the guide text legend:
 *
 *   GOLD   = use now (items for the current step, ground items to take)
 *   ORANGE = drop to juggle (inventory stacks the juggling advisor says
 *            to drop at your feet, then pick back up)
 *   GREEN  = click / talk (NPC or object for the current step)
 *   BLUE   = stand here (destination tile)
 */
final class HighlightColors
{
	static final Color USE_NOW = new Color(0xC9, 0xA2, 0x27);
	static final Color DROP_TO_JUGGLE = new Color(0xE8, 0x7A, 0x1E);
	static final Color CLICK_TALK = new Color(0x4C, 0xB8, 0x4C);
	static final Color STAND_HERE = new Color(0x3E, 0x8E, 0xDE);

	static final String LEGEND =
		"Gold = use now · Orange = drop to juggle · "
			+ "Green = click/talk · Blue tile = stand here";

	private HighlightColors()
	{
	}

	static Color translucent(Color color, int alpha)
	{
		return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
	}
}
