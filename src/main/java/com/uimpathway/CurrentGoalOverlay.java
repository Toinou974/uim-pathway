package com.uimpathway;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import net.runelite.client.ui.overlay.OverlayPanel;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.components.LineComponent;
import net.runelite.client.ui.overlay.components.ProgressBarComponent;
import net.runelite.client.ui.overlay.components.TitleComponent;

/**
 * Minimal overlay for the chosen goal: goal, live counter, ETA only.
 * Why/how and Advisor28 live in the sidebar panel.
 *
 * Styled to match the panel: translucent dark stone, parchment text,
 * gold title/ETA, green progress bar.
 */
final class CurrentGoalOverlay extends OverlayPanel
{
	private static final Color BACKGROUND = new Color(0x17, 0x17, 0x16, 214);
	private static final Color TITLE = new Color(0xE8, 0xC5, 0x4A);
	private static final Color TEXT = new Color(0xE8, 0xE0, 0xC8);
	private static final Color ETA = new Color(0xFF, 0xD7, 0x5C);
	private static final Color BAR_FILL = new Color(0x7A, 0xC7, 0x4F);
	private static final Color BAR_TRACK = new Color(0x38, 0x37, 0x33);

	private final UimPathwayPlugin plugin;
	private final UimPathwayConfig config;

	CurrentGoalOverlay(UimPathwayPlugin plugin, UimPathwayConfig config)
	{
		super(plugin);
		this.plugin = plugin;
		this.config = config;
		setPosition(OverlayPosition.TOP_LEFT);
		panelComponent.setBackgroundColor(BACKGROUND);
		panelComponent.setBorder(new Rectangle(9, 7, 9, 7));
		panelComponent.setGap(new java.awt.Point(0, 3));
		panelComponent.setPreferredSize(new Dimension(228, 0));
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (!config.showOverlay() || !plugin.isLoggedIn())
		{
			return null;
		}
		Engine.Eval chosen = plugin.chosenEval();
		if (chosen == null)
		{
			return null;
		}

		panelComponent.getChildren().add(TitleComponent.builder()
			.text(chosen.upgrade.title)
			.color(TITLE)
			.build());

		if (config.showProgress())
		{
			String progress = plugin.counter().progressLine(plugin.state(), chosen);
			if (progress != null)
			{
				panelComponent.getChildren().add(LineComponent.builder()
					.left(progress)
					.leftColor(TEXT)
					.build());
			}
			double fraction = plugin.counter().progressFraction(plugin.state(), chosen);
			if (fraction >= 0)
			{
				ProgressBarComponent bar = new ProgressBarComponent();
				bar.setMinimum(0);
				bar.setMaximum(100);
				bar.setValue(fraction * 100);
				bar.setForegroundColor(BAR_FILL);
				bar.setBackgroundColor(BAR_TRACK);
				bar.setFontColor(TEXT);
				bar.setLabelDisplayMode(
					ProgressBarComponent.LabelDisplayMode.PERCENTAGE);
				panelComponent.getChildren().add(bar);
			}
		}

		if (config.showEta())
		{
			String eta = plugin.counter().etaLine(plugin.state(), System.currentTimeMillis());
			if (eta != null)
			{
				panelComponent.getChildren().add(LineComponent.builder()
					.left(eta)
					.leftColor(ETA)
					.build());
			}
		}

		return super.render(graphics);
	}
}
