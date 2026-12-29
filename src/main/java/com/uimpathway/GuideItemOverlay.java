package com.uimpathway;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import javax.inject.Inject;
import net.runelite.api.widgets.WidgetItem;
import net.runelite.client.ui.overlay.WidgetItemOverlay;

/**
 * Highlights items in inventory and equipment in the shared colour
 * system (HighlightColors): GOLD = use now (the open guide step's
 * required items), ORANGE = drop to juggle (stacks the juggling advisor
 * says to drop for this step). Active only while a "?" guide is open.
 */
final class GuideItemOverlay extends WidgetItemOverlay
{
	private final UimPathwayPlugin plugin;
	private final UimPathwayConfig config;

	@Inject
	GuideItemOverlay(UimPathwayPlugin plugin, UimPathwayConfig config)
	{
		super();
		this.plugin = plugin;
		this.config = config;
		showOnInventory();
		showOnEquipment();
	}

	@Override
	public void renderItemOverlay(Graphics2D graphics, int itemId, WidgetItem itemWidget)
	{
		if (!config.showHighlights())
		{
			return;
		}
		GuideStep step = plugin.currentGuideStep();
		if (step == null)
		{
			return;
		}
		Color color = null;
		for (int id : step.highlightItems)
		{
			if (id == itemId)
			{
				color = HighlightColors.USE_NOW;
				break;
			}
		}
		if (color == null && plugin.currentJuggleDropItemIds().contains(itemId))
		{
			color = HighlightColors.DROP_TO_JUGGLE;
		}
		if (color != null)
		{
			Rectangle bounds = itemWidget.getCanvasBounds();
			graphics.setColor(HighlightColors.translucent(color, 0x40));
			graphics.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
			graphics.setColor(color);
			graphics.drawRect(bounds.x, bounds.y, bounds.width - 1, bounds.height - 1);
			graphics.drawRect(bounds.x + 1, bounds.y + 1,
				bounds.width - 3, bounds.height - 3);
		}
	}
}
