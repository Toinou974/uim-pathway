package com.uimpathway;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import net.runelite.client.ui.overlay.OverlayPanel;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.components.LineComponent;
import net.runelite.client.ui.overlay.components.TitleComponent;

/**
 * Minimal current-goal overlay: goal, live progress and ETA only.
 * Why / what it unlocks / what comes next live in the sidebar panel.
 */
final class CurrentGoalOverlay extends OverlayPanel
{
	private final UimPathwayPlugin plugin;
	private final UimPathwayConfig config;

	CurrentGoalOverlay(UimPathwayPlugin plugin, UimPathwayConfig config)
	{
		super(plugin);
		this.plugin = plugin;
		this.config = config;
		setPosition(OverlayPosition.TOP_LEFT);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (!config.showOverlay())
		{
			return null;
		}
		GoalEngine.Evaluation current = plugin.currentEvaluation();
		if (current == null)
		{
			return null;
		}

		panelComponent.getChildren().add(TitleComponent.builder()
			.text(current.goal.title)
			.color(Color.WHITE)
			.build());

		if (config.showProgress())
		{
			panelComponent.getChildren().add(LineComponent.builder()
				.left(current.progress)
				.leftColor(Color.LIGHT_GRAY)
				.build());
		}

		if (config.showEta())
		{
			String eta = plugin.currentEta(current);
			if (eta != null)
			{
				panelComponent.getChildren().add(LineComponent.builder()
					.left(eta)
					.leftColor(new Color(0xFF, 0xD7, 0x5C))
					.build());
			}
		}

		return super.render(graphics);
	}
}
