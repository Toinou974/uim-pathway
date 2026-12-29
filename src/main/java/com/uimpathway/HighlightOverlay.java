package com.uimpathway;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Polygon;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.NPC;
import net.runelite.api.Perspective;
import net.runelite.api.Tile;
import net.runelite.api.TileItem;
import net.runelite.api.TileObject;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.coords.WorldPoint;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.outline.ModelOutlineRenderer;

/**
 * Scene highlighting for the open "?" guide step only, in the shared
 * colour system (HighlightColors): NPC/object to click or talk to is
 * GREEN, ground items to take are GOLD (use now), and the destination
 * tile is BLUE (stand here). Nothing is highlighted with no guide open.
 */
final class HighlightOverlay extends Overlay
{
	private final UimPathwayPlugin plugin;
	private final UimPathwayConfig config;
	private final Client client;
	private final ModelOutlineRenderer outlineRenderer;

	@Inject
	HighlightOverlay(UimPathwayPlugin plugin, UimPathwayConfig config,
		Client client, ModelOutlineRenderer outlineRenderer)
	{
		super(plugin);
		this.plugin = plugin;
		this.config = config;
		this.client = client;
		this.outlineRenderer = outlineRenderer;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_SCENE);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (!config.showHighlights() || !plugin.isLoggedIn())
		{
			return null;
		}
		GuideStep step = plugin.currentGuideStep();
		if (step == null)
		{
			return null;
		}
		
		if (step.highlightNpc != null)
		{
			for (NPC npc : plugin.trackedNpcs())
			{
				if (step.highlightNpc.equalsIgnoreCase(npc.getName()))
				{
					outlineRenderer.drawOutline(npc, 2, HighlightColors.CLICK_TALK, 4);
				}
			}
		}
		if (step.highlightObject != null)
		{
			for (TileObject object : plugin.trackedObjects())
			{
				String name = client.getObjectDefinition(object.getId()) == null
					? null : client.getObjectDefinition(object.getId()).getName();
				if (step.highlightObject.equalsIgnoreCase(name))
				{
					outlineRenderer.drawOutline(object, 2, HighlightColors.CLICK_TALK, 4);
				}
			}
		}
		for (int itemId : step.highlightItems)
		{
			for (Tile tile : plugin.trackedGroundItems().keySet())
			{
				for (TileItem item : plugin.trackedGroundItems().get(tile))
				{
					if (item.getId() == itemId && tile.getItemLayer() != null)
					{
						outlineRenderer.drawOutline(tile.getItemLayer(), item, 2, HighlightColors.USE_NOW, 4);
					}
				}
			}
		}
		WorldPoint destination = plugin.bringMeThereTarget();
		if (destination != null)
		{
			LocalPoint local = LocalPoint.fromWorld(client, destination);
			if (local != null)
			{
				Polygon poly = Perspective.getCanvasTilePoly(client, local);
				if (poly != null)
				{
					graphics.setColor(HighlightColors.translucent(
						HighlightColors.STAND_HERE, 0x55));
					graphics.fillPolygon(poly);
					graphics.setColor(HighlightColors.STAND_HERE);
					graphics.drawPolygon(poly);
				}
			}
		}
		return null;
	}
}
