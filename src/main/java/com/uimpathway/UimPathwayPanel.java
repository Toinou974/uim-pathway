package com.uimpathway;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.PluginPanel;

/**
 * Sidebar panel: why the current goal, what it unlocks, smaller steps,
 * what can be done now, next goals, and manual ticks. The overlay stays
 * minimal; all explanation lives here.
 */
final class UimPathwayPanel extends PluginPanel
{
	private final UimPathwayPlugin plugin;
	private final Consumer<PathwayGoal> onToggleManual;
	private final JPanel content = new JPanel();
	private final JTextField search = new JTextField();
	private String lastSignature = "";

	UimPathwayPanel(UimPathwayPlugin plugin, Consumer<PathwayGoal> onToggleManual)
	{
		this.plugin = plugin;
		this.onToggleManual = onToggleManual;
		setLayout(new BorderLayout());
		setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		setBackground(ColorScheme.DARK_GRAY_COLOR);

		JLabel title = new JLabel("UIM Pathway");
		title.setFont(FontManager.getRunescapeBoldFont());
		title.setForeground(Color.WHITE);
		add(title, BorderLayout.NORTH);

		search.setToolTipText("Search goals");
		search.getDocument().addDocumentListener(new DocumentListener()
		{
			@Override
			public void insertUpdate(DocumentEvent e)
			{
				lastSignature = "";
				refresh();
			}

			@Override
			public void removeUpdate(DocumentEvent e)
			{
				lastSignature = "";
				refresh();
			}

			@Override
			public void changedUpdate(DocumentEvent e)
			{
				lastSignature = "";
				refresh();
			}
		});

		content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
		content.setBackground(ColorScheme.DARK_GRAY_COLOR);

		JPanel top = new JPanel(new BorderLayout(0, 6));
		top.setBackground(ColorScheme.DARK_GRAY_COLOR);
		top.add(search, BorderLayout.SOUTH);
		add(top, BorderLayout.NORTH);
		add(content, BorderLayout.CENTER);
	}

	void refresh()
	{
		if (!SwingUtilities.isEventDispatchThread())
		{
			SwingUtilities.invokeLater(this::refresh);
			return;
		}
		List<GoalEngine.Evaluation> evals = plugin.evaluations();
		String query = search.getText().trim().toLowerCase();
		String signature = plugin.panelSignature() + "|" + query;
		if (signature.equals(lastSignature))
		{
			return;
		}
		lastSignature = signature;

		content.removeAll();
		if (evals.isEmpty() || !plugin.isLoggedIn())
		{
			content.add(label("Log in to see your pathway.", Color.LIGHT_GRAY));
			content.revalidate();
			content.repaint();
			return;
		}

		GoalEngine.Evaluation current = GoalEngine.currentGoal(evals);
		long done = evals.stream().filter(e -> e.complete).count();
		content.add(label(done + "/" + evals.size() + " goals complete", Color.LIGHT_GRAY));
		content.add(spacer(8));

		if (current != null)
		{
			content.add(heading("Current goal - step " + current.step));
			content.add(label(current.goal.title, Color.WHITE));
			content.add(label(current.progress, Color.LIGHT_GRAY));
			String eta = plugin.currentEta(current);
			if (eta != null)
			{
				content.add(label(eta, new Color(0xFF, 0xD7, 0x5C)));
				content.add(label("Rate basis: " + plugin.etaBasis(current), Color.GRAY));
			}
			content.add(label("Why: " + current.goal.why, Color.LIGHT_GRAY));
			GoalEngine.Evaluation next = nextIncomplete(evals, current);
			if (next != null)
			{
				content.add(label("Next: " + next.goal.title, Color.LIGHT_GRAY));
			}
			if (!current.goal.smallSteps.isEmpty())
			{
				content.add(heading("Smaller steps"));
				for (String step : current.goal.smallSteps)
				{
					content.add(label("- " + step, Color.LIGHT_GRAY));
				}
			}
			if (!current.missing.isEmpty())
			{
				content.add(label("Still needs: " + String.join(", ", current.missing), Color.ORANGE));
			}
			content.add(spacer(10));
		}
		else
		{
			content.add(heading("Pathway complete"));
			content.add(spacer(10));
		}

		List<GoalEngine.Evaluation> canDo = GoalEngine.canDoNow(evals, 25);
		if (!canDo.isEmpty())
		{
			content.add(heading("Can do now"));
			for (GoalEngine.Evaluation e : canDo)
			{
				content.add(goalRow(e));
			}
			content.add(spacer(10));
		}

		List<GoalEngine.Evaluation> almost = GoalEngine.almostThere(evals, 25);
		if (!almost.isEmpty())
		{
			content.add(heading("Almost there"));
			for (GoalEngine.Evaluation e : almost)
			{
				content.add(label(e.step + ". " + e.goal.title, Color.WHITE));
				content.add(label("Needs: " + String.join(", ", e.missing), Color.ORANGE));
			}
			content.add(spacer(10));
		}

		content.add(heading(query.isEmpty() ? "Next goals" : "Search results"));
		int shown = 0;
		for (GoalEngine.Evaluation e : evals)
		{
			if (query.isEmpty())
			{
				if (e.complete || shown >= 10)
				{
					continue;
				}
			}
			else if (!e.goal.title.toLowerCase().contains(query))
			{
				continue;
			}
			content.add(goalRow(e));
			shown++;
			if (shown >= 50)
			{
				break;
			}
		}

		content.revalidate();
		content.repaint();
	}

	private Component goalRow(GoalEngine.Evaluation e)
	{
		JPanel row = new JPanel(new BorderLayout());
		row.setBackground(ColorScheme.DARK_GRAY_COLOR);
		row.setAlignmentX(Component.LEFT_ALIGNMENT);
		row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

		JLabel text = label(e.step + ". " + e.goal.title + (e.complete ? " (done)" : ""),
			e.complete ? Color.GRAY : Color.WHITE);
		row.add(text, BorderLayout.CENTER);

		if (e.goal.isManual())
		{
			JCheckBox tick = new JCheckBox();
			tick.setSelected(plugin.isManuallyTicked(e.goal));
			tick.setBackground(ColorScheme.DARK_GRAY_COLOR);
			tick.setToolTipText("Mark done");
			tick.addActionListener(ev -> onToggleManual.accept(e.goal));
			row.add(tick, BorderLayout.EAST);
		}
		return row;
	}

	private static GoalEngine.Evaluation nextIncomplete(List<GoalEngine.Evaluation> evals,
		GoalEngine.Evaluation current)
	{
		boolean seen = false;
		for (GoalEngine.Evaluation e : evals)
		{
			if (e == current)
			{
				seen = true;
				continue;
			}
			if (seen && !e.complete)
			{
				return e;
			}
		}
		return null;
	}

	private static JLabel heading(String text)
	{
		JLabel label = label(text, new Color(0xFF, 0xD7, 0x5C));
		label.setFont(FontManager.getRunescapeBoldFont());
		return label;
	}

	private static JLabel label(String text, Color color)
	{
		JLabel label = new JLabel("<html><body style='width:180px'>" + escape(text) + "</body></html>");
		label.setForeground(color);
		label.setFont(FontManager.getRunescapeSmallFont());
		label.setAlignmentX(Component.LEFT_ALIGNMENT);
		return label;
	}

	private static JPanel spacer(int height)
	{
		JPanel panel = new JPanel();
		panel.setBackground(ColorScheme.DARK_GRAY_COLOR);
		panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
		panel.setPreferredSize(new Dimension(1, height));
		return panel;
	}

	private static String escape(String text)
	{
		return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
	}
}
