package com.uimpathway;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.PluginPanel;

/**
 * Sidebar panel: a pathway window around the chosen goal, the full upgrade
 * list with owned toggles, and Advisor28 — the UIM companion named for the
 * 28 inventory slots (and 28 looting-bag slots) every UIM lives out of.
 * All explanation lives here; the overlay shows only goal + counter + ETA.
 *
 * Visual language: dark stone, parchment text, OSRS gold used sparingly,
 * rounded cards, medallion nodes, real buttons with hover states.
 */
final class UimPathwayPanel extends PluginPanel
{
	// --- theme ---
	static final Color GOLD = new Color(0xC9, 0xA2, 0x27);
	static final Color GOLD_BRIGHT = new Color(0xE8, 0xC5, 0x4A);
	static final Color GOLD_DARK = new Color(0x2B, 0x24, 0x13);
	static final Color GREEN = new Color(0x7A, 0xC7, 0x4F);
	static final Color GREEN_DARK = new Color(0x1E, 0x2B, 0x16);
	static final Color TEXT = new Color(0xE8, 0xE0, 0xC8);
	static final Color MUTED = new Color(0xA8, 0x9F, 0x88);
	static final Color FAINT = new Color(0x7D, 0x76, 0x64);
	static final Color CARD = new Color(0x26, 0x26, 0x24);
	static final Color CARD_HOVER = new Color(0x2E, 0x2D, 0x29);
	static final Color CARD_BORDER = new Color(0x42, 0x40, 0x38);
	static final Color INSET = new Color(0x17, 0x17, 0x16);
	static final Color TRACK = new Color(0x38, 0x37, 0x33);
	static final Color WARN = new Color(0xE0, 0x8A, 0x4E);
	static final int RADIUS = 8;

	enum Tab
	{
		PATH, UPGRADES, ADVISOR28
	}

	private final UimPathwayPlugin plugin;
	private final JPanel content = new JPanel();
	private final SearchField search = new SearchField();
	private final JLabel countLabel = new JLabel("");
	private final JPanel tabHolder = column();
	private final JPanel searchHolder = column();
	private Tab tab = Tab.PATH;
	private String selectedId;
	private boolean detailOpen;
	private Advisor28.Answer advisor28Answer;
	private String lastSignature = "";

	UimPathwayPanel(UimPathwayPlugin plugin)
	{
		this.plugin = plugin;
		setLayout(new BorderLayout());
		setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		setBackground(ColorScheme.DARK_GRAY_COLOR);

		JPanel header = column();
		JPanel titleRow = new JPanel(new BorderLayout(8, 0));
		titleRow.setOpaque(false);
		titleRow.setAlignmentX(LEFT_ALIGNMENT);
		titleRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
		titleRow.add(new Medallion(30), BorderLayout.WEST);
		JLabel title = new JLabel("UIM Pathway");
		title.setFont(FontManager.getRunescapeBoldFont().deriveFont(16f));
		title.setForeground(TEXT);
		titleRow.add(title, BorderLayout.CENTER);
		countLabel.setFont(FontManager.getRunescapeBoldFont());
		countLabel.setForeground(GOLD_BRIGHT);
		titleRow.add(countLabel, BorderLayout.EAST);
		header.add(titleRow);
		header.add(Box.createVerticalStrut(10));
		header.add(tabHolder);
		header.add(Box.createVerticalStrut(8));

		search.setToolTipText("Search upgrades");
		search.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
		search.setAlignmentX(LEFT_ALIGNMENT);
		search.getDocument().addDocumentListener(new DocumentListener()
		{
			@Override
			public void insertUpdate(DocumentEvent e)
			{
				forceRefresh();
			}

			@Override
			public void removeUpdate(DocumentEvent e)
			{
				forceRefresh();
			}

			@Override
			public void changedUpdate(DocumentEvent e)
			{
				forceRefresh();
			}
		});
		searchHolder.add(search);
		searchHolder.setVisible(false);
		header.add(searchHolder);
		add(header, BorderLayout.NORTH);

		content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
		content.setOpaque(false);
		JScrollPane scroll = new JScrollPane(content);
		scroll.setBorder(null);
		scroll.setOpaque(false);
		scroll.getViewport().setOpaque(false);
		scroll.getVerticalScrollBar().setUnitIncrement(16);
		scroll.getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));
		add(scroll, BorderLayout.CENTER);
	}

	void forceRefresh()
	{
		lastSignature = "";
		refresh();
	}

	void refresh()
	{
		if (!SwingUtilities.isEventDispatchThread())
		{
			SwingUtilities.invokeLater(this::refresh);
			return;
		}
		String signature = plugin.panelSignature() + '|' + tab + '|'
			+ search.getText() + '|' + selectedId + '|' + detailOpen + '|'
			+ (advisor28Answer == null ? "" : advisor28Answer.eval.upgrade.id);
		if (signature.equals(lastSignature))
		{
			return;
		}
		lastSignature = signature;
		rebuild();
	}

	private void rebuild()
	{
		content.removeAll();
		List<Engine.Eval> evals = plugin.evaluations();
		countLabel.setText(Engine.unlockedCount(evals) + "/" + evals.size());
		tabHolder.removeAll();
		tabHolder.add(tabBar());
		tabHolder.revalidate();

		if (!plugin.isLoggedIn())
		{
			searchHolder.setVisible(false);
			content.add(Box.createVerticalStrut(6));
			content.add(heading("Log in to see your pathway", GOLD));
			content.add(Box.createVerticalStrut(6));
			content.add(wrapped("Upgrades you already have are detected from your "
				+ "account; anything missed can be toggled by hand.", MUTED));
			content.revalidate();
			content.repaint();
			return;
		}

		boolean guideOpen = plugin.guideUpgradeId() != null;
		Engine.Eval selected = selectedEval(evals);
		searchHolder.setVisible(tab == Tab.UPGRADES && !detailOpen && !guideOpen);

		// One view at a time: guide replaces detail, detail replaces the tab.
		if (guideOpen)
		{
			content.add(guideView(evals));
		}
		else if (detailOpen && selected != null)
		{
			content.add(detailView(selected));
		}
		else if (tab == Tab.PATH)
		{
			content.add(pathView(evals));
		}
		else if (tab == Tab.UPGRADES)
		{
			String query = search.getText().trim().toLowerCase();
			content.add(query.isEmpty() ? upgradesView(evals)
				: searchResults(evals, query));
		}
		else
		{
			content.add(advisor28View());
		}

		content.revalidate();
		content.repaint();
	}

	// --- tabs ---

	private JPanel tabBar()
	{
		JPanel bar = new RoundedPanel(INSET, CARD_BORDER, RADIUS);
		bar.setLayout(new GridLayout(1, 3, 4, 0));
		bar.setBorder(BorderFactory.createEmptyBorder(3, 3, 3, 3));
		bar.setAlignmentX(LEFT_ALIGNMENT);
		bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
		for (Tab t : Tab.values())
		{
			String label = t == Tab.PATH ? "Path"
				: t == Tab.UPGRADES ? "Upgrades" : "Advisor28";
			StyledButton button = new StyledButton(label,
				tab == t ? StyledButton.Variant.TAB_ACTIVE : StyledButton.Variant.TAB);
			button.addActionListener(e ->
			{
				tab = t;
				detailOpen = false;
				forceRefresh();
			});
			bar.add(button);
		}
		return bar;
	}

	// --- path tab ---

	private JPanel pathView(List<Engine.Eval> evals)
	{
		JPanel panel = column();
		Engine.Eval chosen = plugin.chosenEval();
		int centre = chosen == null ? 0 : chosen.index;

		List<Engine.Eval> window = new ArrayList<>();
		for (Engine.Eval e : evals)
		{
			if (!plugin.showUnlocked() && e.unlocked && e != chosen)
			{
				continue;
			}
			window.add(e);
		}
		int centrePos = 0;
		for (int i = 0; i < window.size(); i++)
		{
			if (window.get(i).index == centre)
			{
				centrePos = i;
				break;
			}
		}
		int from = Math.max(0, Math.min(centrePos - 3, Math.max(0, window.size() - 9)));
		int to = Math.min(window.size(), from + 9);
		List<Engine.Eval> slice = new ArrayList<>(window.subList(from, to));

		panel.add(new PathwayView(slice,
			chosen == null ? null : chosen.upgrade.id, selectedId, id ->
			{
				selectedId = id;
				detailOpen = true;
				forceRefresh();
			}));
		if (chosen != null)
		{
			panel.add(Box.createVerticalStrut(8));
			panel.add(currentGoalFooter(chosen));
		}
		return panel;
	}

	/** One calm footer line: current goal, its counter, and the ? button. */
	private JPanel currentGoalFooter(Engine.Eval chosen)
	{
		JPanel footer = new JPanel(new BorderLayout(8, 0));
		footer.setOpaque(false);
		footer.setAlignmentX(LEFT_ALIGNMENT);
		footer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
		footer.setBorder(BorderFactory.createCompoundBorder(
			BorderFactory.createMatteBorder(1, 0, 0, 0, CARD_BORDER),
			BorderFactory.createEmptyBorder(8, 2, 0, 0)));
		JPanel text = column();
		JTextArea title = wrapped("▶ " + chosen.upgrade.title, GOLD_BRIGHT);
		title.setFont(FontManager.getRunescapeBoldFont());
		text.add(title);
		String progress = plugin.counter().progressLine(plugin.state(), chosen);
		text.add(wrapped(progress == null ? chosen.progress : progress, MUTED));
		footer.add(text, BorderLayout.CENTER);
		StyledButton help = new StyledButton("?",
			StyledButton.Variant.OUTLINE_GOLD);
		help.setToolTipText("How to: step-by-step guide for this goal");
		help.setMaximumSize(new Dimension(34, 30));
		help.setPreferredSize(new Dimension(34, 30));
		help.addActionListener(e ->
		{
			selectedId = chosen.upgrade.id;
			plugin.openGuide(chosen.upgrade);
		});
		footer.add(help, BorderLayout.EAST);
		return footer;
	}

	// --- upgrades tab ---

	private JPanel upgradesView(List<Engine.Eval> evals)
	{
		JPanel panel = column();
		panel.add(showUnlockedToggle());
		Upgrade.Category current = null;
		for (Engine.Eval e : evals)
		{
			if (!plugin.showUnlocked() && e.unlocked)
			{
				continue;
			}
			if (e.upgrade.category != current)
			{
				current = e.upgrade.category;
				panel.add(Box.createVerticalStrut(10));
				panel.add(sectionHeading(current.label));
				panel.add(Box.createVerticalStrut(4));
			}
			panel.add(upgradeRow(e));
			panel.add(Box.createVerticalStrut(4));
		}
		return panel;
	}

	private JPanel upgradeRow(Engine.Eval e)
	{
		boolean isChosen = plugin.chosenEval() != null
			&& plugin.chosenEval().upgrade.id.equals(e.upgrade.id);
		RoundedPanel row = new RoundedPanel(
			isChosen ? GOLD_DARK : new Color(0, 0, 0, 0),
			isChosen ? GOLD : new Color(0, 0, 0, 0), RADIUS);
		row.setHoverFill(isChosen ? GOLD_DARK : CARD_HOVER);
		row.setLayout(new BorderLayout(7, 0));
		row.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
		row.setAlignmentX(LEFT_ALIGNMENT);
		row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
		row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

		JCheckBox owned = new JCheckBox();
		owned.setSelected(e.unlocked);
		owned.setOpaque(false);
		owned.setToolTipText(e.overridden
			? "Your toggle. Untick/tick to correct detection."
			: "Detected from your account. Tick/untick to override.");
		owned.addActionListener(ev -> plugin.setOwned(e.upgrade, owned.isSelected()));
		row.add(owned, BorderLayout.WEST);

		JPanel text = column();
		JTextArea title = wrapped(e.upgrade.title, e.unlocked ? GREEN : TEXT);
		title.setFont(FontManager.getRunescapeBoldFont());
		text.add(title);
		text.add(wrapped(isChosen ? "Your goal · " + e.progress : e.progress,
			isChosen ? GOLD_BRIGHT : FAINT));
		row.add(text, BorderLayout.CENTER);

		JLabel chevron = new JLabel("›");
		chevron.setForeground(FAINT);
		chevron.setFont(FontManager.getRunescapeBoldFont().deriveFont(15f));
		row.add(chevron, BorderLayout.EAST);

		MouseAdapter select = new MouseAdapter()
		{
			@Override
			public void mouseClicked(MouseEvent ev)
			{
				selectedId = e.upgrade.id;
				detailOpen = true;
				forceRefresh();
			}
		};
		row.addMouseListener(select);
		text.addMouseListener(select);
		title.addMouseListener(select);
		return row;
	}

	// --- Advisor28 tab ---

	private JPanel advisor28View()
	{
		JPanel panel = column();

		JPanel hero = column();
		JPanel heroRow = new JPanel(new BorderLayout(9, 0));
		heroRow.setOpaque(false);
		heroRow.setAlignmentX(LEFT_ALIGNMENT);
		heroRow.add(new Medallion(38), BorderLayout.WEST);
		JPanel heroText = column();
		heroText.add(heading("Advisor28", GOLD_BRIGHT));
		heroText.add(wrapped("28 slots, one path. Advisor28 reads your stats, "
			+ "quests, inventory and unlocked upgrades, then gives one answer: "
			+ "the upgrade worth doing next, and why.", MUTED));
		heroRow.add(heroText, BorderLayout.CENTER);
		hero.add(heroRow);
		hero.add(Box.createVerticalStrut(9));
		StyledButton ask = new StyledButton("Ask Advisor28",
			StyledButton.Variant.GOLD);
		ask.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
		ask.setAlignmentX(LEFT_ALIGNMENT);
		ask.addActionListener(e ->
		{
			advisor28Answer = plugin.askAdvisor28();
			if (advisor28Answer != null)
			{
				selectedId = advisor28Answer.eval.upgrade.id;
			}
			forceRefresh();
		});
		hero.add(ask);
		panel.add(hero);
		panel.add(Box.createVerticalStrut(8));

		if (advisor28Answer != null)
		{
			JPanel card = column();
			JLabel from = new JLabel("Advisor28:");
			from.setFont(FontManager.getRunescapeSmallFont());
			from.setForeground(GOLD);
			card.add(from);
			card.add(Box.createVerticalStrut(2));
			JTextArea headline = wrapped(advisor28Answer.headline, TEXT);
			headline.setFont(FontManager.getRunescapeBoldFont().deriveFont(14f));
			card.add(headline);
			card.add(Box.createVerticalStrut(4));
			card.add(wrapped(advisor28Answer.why, TEXT));
			if (!advisor28Answer.unlocksNext.isEmpty())
			{
				card.add(Box.createVerticalStrut(4));
				card.add(wrapped(advisor28Answer.unlocksNext, MUTED));
			}
			card.add(Box.createVerticalStrut(8));
			StyledButton setGoal = new StyledButton("Set as goal",
				StyledButton.Variant.GOLD);
			setGoal.setAlignmentX(LEFT_ALIGNMENT);
			setGoal.addActionListener(e ->
			{
				plugin.setChosenGoal(advisor28Answer.eval.upgrade);
				tab = Tab.PATH;
				detailOpen = false;
				forceRefresh();
			});
			card.add(setGoal);
			panel.add(card);
			panel.add(Box.createVerticalStrut(8));
		}

		String repeatables = plugin.repeatables().statusLine(System.currentTimeMillis());
		if (repeatables != null)
		{
			JPanel card = column();
			card.add(heading("Repeatables", GOLD));
			card.add(Box.createVerticalStrut(3));
			card.add(wrapped(repeatables, TEXT));
			panel.add(card);
			panel.add(Box.createVerticalStrut(8));
		}
		panel.add(atRiskCard());
		return panel;
	}

	// --- "?" guide ---

	private JPanel guideView(List<Engine.Eval> evals)
	{
		JPanel panel = column();
		String guideId = plugin.guideUpgradeId();
		Engine.Eval guideEval = null;
		for (Engine.Eval e : evals)
		{
			if (e.upgrade.id.equals(guideId))
			{
				guideEval = e;
				break;
			}
		}
		List<GuideStep> steps = plugin.guideSteps();
		int current = plugin.guideStepIndex();

		JPanel card = column();
		JTextArea heading = wrapped("How to: "
			+ (guideEval == null ? guideId : guideEval.upgrade.title), GOLD_BRIGHT);
		heading.setFont(FontManager.getRunescapeBoldFont().deriveFont(14f));
		card.add(heading);
		if (!steps.isEmpty())
		{
			JLabel progress = new JLabel("Step " + Math.min(current + 1, steps.size())
				+ " of " + steps.size());
			progress.setFont(FontManager.getRunescapeSmallFont());
			progress.setForeground(MUTED);
			card.add(progress);
			card.add(Box.createVerticalStrut(5));
			card.add(new ProgressBar(steps.isEmpty() ? 0
				: Math.min(1, (current + 1) / (double) steps.size()), GOLD));
		}
		card.add(Box.createVerticalStrut(5));
		card.add(wrapped(HighlightColors.LEGEND, MUTED));
		card.add(Box.createVerticalStrut(8));

		for (int i = 0; i < steps.size(); i++)
		{
			GuideStep step = steps.get(i);
			boolean done = step.isComplete(plugin.state()) || i < current;
			boolean active = i == current && !done;
			RoundedPanel stepRow = new RoundedPanel(
				active ? GOLD_DARK : INSET,
				active ? GOLD : CARD_BORDER, RADIUS);
			stepRow.setLayout(new BorderLayout(7, 0));
			stepRow.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
			stepRow.setAlignmentX(LEFT_ALIGNMENT);
			stepRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));
			JLabel marker = new JLabel(done ? "✓" : active ? "▶" : String.valueOf(i + 1));
			marker.setFont(FontManager.getRunescapeBoldFont());
			marker.setForeground(done ? GREEN : active ? GOLD_BRIGHT : FAINT);
			marker.setVerticalAlignment(JLabel.TOP);
			stepRow.add(marker, BorderLayout.WEST);
			JTextArea line = wrapped(step.text, done ? FAINT : active ? TEXT : MUTED);
			if (active)
			{
				line.setFont(FontManager.getRunescapeBoldFont());
			}
			JPanel stepBody = column();
			stepBody.add(line);
			String targetLine = step.targetLine(plugin.state());
			if (targetLine != null)
			{
				stepBody.add(Box.createVerticalStrut(3));
				JLabel target = new JLabel(targetLine);
				target.setFont(FontManager.getRunescapeBoldFont());
				target.setForeground(done ? FAINT : GOLD_BRIGHT);
				stepBody.add(target);
				double fraction = step.targetFraction(plugin.state());
				if (fraction >= 0 && !done)
				{
					stepBody.add(Box.createVerticalStrut(3));
					stepBody.add(new ProgressBar(fraction, GREEN));
				}
			}
			stepRow.add(stepBody, BorderLayout.CENTER);
			card.add(stepRow);
			card.add(Box.createVerticalStrut(4));
		}

		GuideStep step = plugin.currentGuideStep();
		if (step != null && step.freeSlotsNeeded > 0)
		{
			card.add(Box.createVerticalStrut(2));
			card.add(juggleCard(step));
			card.add(Box.createVerticalStrut(6));
		}

		String travel = plugin.travelLine();
		if (travel != null)
		{
			card.add(wrapped(travel, GOLD_BRIGHT));
			card.add(Box.createVerticalStrut(6));
		}

		JPanel buttons = new JPanel(new GridLayout(1, 3, 5, 0));
		buttons.setOpaque(false);
		buttons.setAlignmentX(LEFT_ALIGNMENT);
		buttons.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
		StyledButton bring = new StyledButton("Bring me there",
			StyledButton.Variant.GOLD);
		bring.setEnabled(step != null && step.destination != null);
		bring.addActionListener(e -> plugin.bringMeThere());
		buttons.add(bring);
		StyledButton next = new StyledButton(
			current >= steps.size() - 1 ? "Done" : "Next step",
			StyledButton.Variant.DARK);
		next.addActionListener(e ->
		{
			if (current >= steps.size() - 1)
			{
				plugin.closeGuide();
			}
			else
			{
				plugin.setGuideStep(current + 1);
			}
		});
		buttons.add(next);
		StyledButton close = new StyledButton("Close ?",
			StyledButton.Variant.DARK);
		close.addActionListener(e -> plugin.closeGuide());
		buttons.add(close);
		card.add(buttons);
		panel.add(card);
		return panel;
	}

	/** Juggling instructions: only here, only on demand via the ? guide. */
	private JPanel juggleCard(GuideStep step)
	{
		JPanel card = new RoundedPanel(GREEN_DARK, GREEN, RADIUS);
		card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
		card.setBorder(BorderFactory.createEmptyBorder(8, 9, 8, 9));
		card.setAlignmentX(LEFT_ALIGNMENT);
		card.add(heading("Inventory juggling (orange = drop these)", GREEN));
		card.add(Box.createVerticalStrut(3));
		java.util.Map<Integer, Integer> inventory = plugin.inventoryStacks();
		java.util.Map<Integer, String> names = new java.util.HashMap<>();
		java.util.Set<Integer> protectedIds = new java.util.HashSet<>();
		for (int id : step.highlightItems)
		{
			protectedIds.add(id);
		}
		for (Integer id : inventory.keySet())
		{
			names.put(id, plugin.itemName(id));
		}
		JuggleAdvisor.Plan plan = JuggleAdvisor.plan(inventory,
			plugin.state().freeSlots, step.freeSlotsNeeded,
			step.processAction == null ? "do the step" : step.processAction,
			protectedIds, names);
		if (!plan.needed)
		{
			card.add(wrapped("You have " + plugin.state().freeSlots
				+ " free slots; this step needs " + step.freeSlotsNeeded
				+ ". No juggling needed.", MUTED));
		}
		else
		{
			for (String instruction : plan.instructions)
			{
				card.add(wrapped("• " + instruction, TEXT));
				card.add(Box.createVerticalStrut(2));
			}
		}
		return card;
	}

	private JPanel atRiskCard()
	{
		JPanel card = column();
		card.add(heading("If you die here (estimate)", WARN));
		card.add(Box.createVerticalStrut(4));
		DeathTracker.AtRisk risk = plugin.currentAtRisk();
		StringBuilder kept = new StringBuilder();
		for (int id : risk.keptItemIds)
		{
			if (kept.length() > 0)
			{
				kept.append(", ");
			}
			kept.append(plugin.itemName(id));
		}
		card.add(wrapped("Kept (" + plugin.keepCount() + "): "
			+ (kept.length() == 0 ? "nothing carried" : kept.toString()), TEXT));
		card.add(Box.createVerticalStrut(3));
		card.add(wrapped("At risk: " + risk.lostItemIds.size() + " stacks, about "
			+ Engine.fmt(risk.lostValue) + " GP. Estimate only — container "
			+ "contents and Wilderness rules differ.", MUTED));
		DeathTracker.DeathPile pile = plugin.deathTracker().lastPile();
		if (pile != null)
		{
			card.add(Box.createVerticalStrut(6));
			card.add(wrapped("Death pile: " + pile.itemIds.size() + " stacks, "
				+ pile.ageMinutes(System.currentTimeMillis()) + "m old.", GOLD_BRIGHT));
			card.add(Box.createVerticalStrut(5));
			StyledButton go = new StyledButton("Bring me to death pile",
				StyledButton.Variant.GOLD);
			go.setAlignmentX(LEFT_ALIGNMENT);
			go.addActionListener(e -> plugin.bringMeToDeathPile());
			card.add(go);
		}
		return card;
	}

	// --- search + detail ---

	private JPanel searchResults(List<Engine.Eval> evals, String query)
	{
		JPanel panel = column();
		panel.add(sectionHeading("Search results"));
		panel.add(Box.createVerticalStrut(5));
		int shown = 0;
		for (Engine.Eval e : evals)
		{
			if (!e.upgrade.title.toLowerCase().contains(query)
				&& !e.upgrade.category.label.toLowerCase().contains(query))
			{
				continue;
			}
			panel.add(upgradeRow(e));
			panel.add(Box.createVerticalStrut(4));
			shown++;
			if (shown >= 30)
			{
				break;
			}
		}
		if (shown == 0)
		{
			panel.add(wrapped("No upgrades match \"" + query + "\".", MUTED));
		}
		else
		{
			panel.add(Box.createVerticalStrut(2));
			panel.add(wrapped("Click a result for details, then Set as goal.", FAINT));
		}
		return panel;
	}

	private JPanel detailView(Engine.Eval e)
	{
		JPanel card = column();
		StyledButton back = new StyledButton("‹ Back", StyledButton.Variant.TAB);
		back.setAlignmentX(LEFT_ALIGNMENT);
		back.setMaximumSize(new Dimension(70, 26));
		back.addActionListener(ev ->
		{
			detailOpen = false;
			forceRefresh();
		});
		card.add(back);
		card.add(Box.createVerticalStrut(10));
		JTextArea title = wrapped(e.upgrade.title, e.unlocked ? GREEN : GOLD_BRIGHT);
		title.setFont(FontManager.getRunescapeBoldFont().deriveFont(15f));
		card.add(title);
		card.add(Box.createVerticalStrut(2));
		JLabel meta = new JLabel(e.upgrade.category.label.toUpperCase()
			+ "  ·  #" + (e.index + 1) + " on the pathway");
		meta.setForeground(FAINT);
		meta.setFont(FontManager.getRunescapeSmallFont());
		card.add(meta);
		card.add(Box.createVerticalStrut(5));
		card.add(wrapped(e.progress, e.unlocked ? GREEN : TEXT));
		double fraction = plugin.counter().progressFraction(plugin.state(), e);
		if (fraction >= 0)
		{
			card.add(Box.createVerticalStrut(5));
			card.add(new ProgressBar(fraction, e.unlocked ? GREEN : GOLD));
		}
		card.add(Box.createVerticalStrut(8));
		card.add(heading("Why", GOLD));
		card.add(Box.createVerticalStrut(2));
		card.add(wrapped(e.upgrade.why, TEXT));
		if (!e.upgrade.how.isEmpty())
		{
			card.add(Box.createVerticalStrut(7));
			card.add(heading("How", GOLD));
			card.add(Box.createVerticalStrut(2));
			card.add(wrapped(e.upgrade.how, MUTED));
		}
		if (!e.missing.isEmpty() && !e.unlocked)
		{
			card.add(Box.createVerticalStrut(7));
			card.add(heading("Needs", WARN));
			card.add(Box.createVerticalStrut(2));
			card.add(wrapped(String.join(", ", e.missing), MUTED));
		}
		card.add(Box.createVerticalStrut(9));

		JPanel buttons = new JPanel(new GridLayout(1, 3, 5, 0));
		buttons.setOpaque(false);
		buttons.setAlignmentX(LEFT_ALIGNMENT);
		buttons.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
		StyledButton setGoal = new StyledButton("Set as goal",
			StyledButton.Variant.GOLD);
		setGoal.addActionListener(ev ->
		{
			plugin.setChosenGoal(e.upgrade);
			detailOpen = false;
			tab = Tab.PATH;
			forceRefresh();
		});
		buttons.add(setGoal);
		StyledButton toggle = new StyledButton(
			e.unlocked ? "Mark not owned" : "Mark owned",
			StyledButton.Variant.DARK);
		toggle.addActionListener(ev -> plugin.setOwned(e.upgrade, !e.unlocked));
		buttons.add(toggle);
		StyledButton help = new StyledButton("? How",
			StyledButton.Variant.OUTLINE_GOLD);
		help.setToolTipText("Step-by-step how-to, highlights and Bring me there");
		help.addActionListener(ev -> plugin.openGuide(e.upgrade));
		buttons.add(help);
		card.add(buttons);
		return card;
	}

	private Engine.Eval selectedEval(List<Engine.Eval> evals)
	{
		if (selectedId != null)
		{
			for (Engine.Eval e : evals)
			{
				if (e.upgrade.id.equals(selectedId))
				{
					return e;
				}
			}
		}
		return plugin.chosenEval();
	}

	// --- small builders / components ---

	private JCheckBox showUnlockedToggle()
	{
		JCheckBox box = new JCheckBox("Show unlocked", plugin.showUnlocked());
		box.setOpaque(false);
		box.setForeground(TEXT);
		box.setFont(FontManager.getRunescapeSmallFont());
		box.setAlignmentX(LEFT_ALIGNMENT);
		box.addActionListener(e -> plugin.setShowUnlocked(box.isSelected()));
		return box;
	}

	private static JPanel column()
	{
		JPanel panel = new JPanel();
		panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
		panel.setOpaque(false);
		panel.setAlignmentX(LEFT_ALIGNMENT);
		return panel;
	}


	private static JLabel heading(String text, Color color)
	{
		JLabel label = new JLabel(text);
		label.setFont(FontManager.getRunescapeBoldFont());
		label.setForeground(color);
		label.setAlignmentX(LEFT_ALIGNMENT);
		return label;
	}

	/** Category heading with a hairline rule filling the rest of the row. */
	private static JPanel sectionHeading(String text)
	{
		JPanel row = new JPanel(new BorderLayout(7, 0));
		row.setOpaque(false);
		row.setAlignmentX(LEFT_ALIGNMENT);
		row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 16));
		JLabel label = heading(text.toUpperCase(), GOLD);
		label.setFont(FontManager.getRunescapeSmallFont());
		row.add(label, BorderLayout.WEST);
		JPanel rule = new JPanel()
		{
			@Override
			protected void paintComponent(Graphics g)
			{
				super.paintComponent(g);
				g.setColor(CARD_BORDER);
				g.fillRect(0, getHeight() / 2, getWidth(), 1);
			}
		};
		rule.setOpaque(false);
		row.add(rule, BorderLayout.CENTER);
		return row;
	}

	private static JTextArea wrapped(String text, Color color)
	{
		JTextArea area = new JTextArea(text);
		area.setLineWrap(true);
		area.setWrapStyleWord(true);
		area.setEditable(false);
		area.setFocusable(false);
		area.setOpaque(false);
		area.setForeground(color);
		area.setFont(FontManager.getRunescapeSmallFont());
		area.setBorder(null);
		area.setMargin(new java.awt.Insets(0, 0, 0, 0));
		area.setAlignmentX(LEFT_ALIGNMENT);
		area.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
		return area;
	}

	/** Rounded filled panel with optional hover fill. */
	static class RoundedPanel extends JPanel
	{
		private final Color fill;
		private final Color borderColor;
		private final int radius;
		private Color hoverFill;
		private boolean hovered;

		RoundedPanel(Color fill, Color borderColor, int radius)
		{
			this.fill = fill;
			this.borderColor = borderColor;
			this.radius = radius;
			setOpaque(false);
		}

		void setHoverFill(Color hoverFill)
		{
			this.hoverFill = hoverFill;
			addMouseListener(new MouseAdapter()
			{
				@Override
				public void mouseEntered(MouseEvent e)
				{
					hovered = true;
					repaint();
				}

				@Override
				public void mouseExited(MouseEvent e)
				{
					hovered = false;
					repaint();
				}
			});
		}

		@Override
		protected void paintComponent(Graphics g)
		{
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
				RenderingHints.VALUE_ANTIALIAS_ON);
			Color bg = hovered && hoverFill != null ? hoverFill : fill;
			g2.setPaint(new GradientPaint(0, 0, lighten(bg, 7),
				0, getHeight(), bg));
			g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1,
				radius * 2, radius * 2);
			g2.setColor(borderColor);
			g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1,
				radius * 2, radius * 2);
			g2.dispose();
			super.paintComponent(g);
		}

		static Color lighten(Color c, int amount)
		{
			return new Color(Math.min(255, c.getRed() + amount),
				Math.min(255, c.getGreen() + amount),
				Math.min(255, c.getBlue() + amount));
		}
	}

	/** Button that looks like a button: rounded fill, hover + pressed states. */
	static final class StyledButton extends JButton
	{
		enum Variant
		{
			GOLD, DARK, OUTLINE_GOLD, TAB, TAB_ACTIVE
		}

		private final Variant variant;
		private boolean hovered;

		StyledButton(String text, Variant variant)
		{
			super(text);
			this.variant = variant;
			setContentAreaFilled(false);
			setBorderPainted(false);
			setFocusPainted(false);
			setOpaque(false);
			setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
			setFont(variant == Variant.GOLD || variant == Variant.TAB_ACTIVE
				? FontManager.getRunescapeBoldFont()
				: FontManager.getRunescapeSmallFont());
			setForeground(foreground());
			setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));
			setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
			addMouseListener(new MouseAdapter()
			{
				@Override
				public void mouseEntered(MouseEvent e)
				{
					hovered = true;
					repaint();
				}

				@Override
				public void mouseExited(MouseEvent e)
				{
					hovered = false;
					repaint();
				}
			});
		}

		private Color foreground()
		{
			switch (variant)
			{
				case GOLD:
					return new Color(0x24, 0x1B, 0x04);
				case TAB_ACTIVE:
				case OUTLINE_GOLD:
					return GOLD_BRIGHT;
				default:
					return TEXT;
			}
		}

		private Color fill()
		{
			if (!isEnabled())
			{
				return TRACK;
			}
			boolean pressed = getModel().isPressed();
			switch (variant)
			{
				case GOLD:
					return pressed ? GOLD : hovered ? GOLD_BRIGHT : GOLD;
				case TAB_ACTIVE:
					return hovered ? new Color(0x36, 0x2C, 0x16) : GOLD_DARK;
				case OUTLINE_GOLD:
					return hovered ? GOLD_DARK : INSET;
				default:
					return pressed ? INSET : hovered ? CARD_HOVER : CARD;
			}
		}

		private Color borderColor()
		{
			if (!isEnabled())
			{
				return CARD_BORDER;
			}
			switch (variant)
			{
				case GOLD:
					return GOLD_BRIGHT;
				case TAB_ACTIVE:
				case OUTLINE_GOLD:
					return GOLD;
				case TAB:
					return new Color(0, 0, 0, 0);
				default:
					return CARD_BORDER;
			}
		}

		@Override
		protected void paintComponent(Graphics g)
		{
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
				RenderingHints.VALUE_ANTIALIAS_ON);
			Color bg = fill();
			g2.setPaint(new GradientPaint(0, 0, RoundedPanel.lighten(bg, 10),
				0, getHeight(), bg));
			g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
			g2.setColor(borderColor());
			g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
			g2.dispose();
			setForeground(isEnabled() ? foreground() : FAINT);
			super.paintComponent(g);
		}
	}

	/** Rounded progress bar: dark track, coloured fill, subtle top sheen. */
	static final class ProgressBar extends JComponent
	{
		private final double fraction;
		private final Color fill;

		ProgressBar(double fraction, Color fill)
		{
			this.fraction = Math.max(0, Math.min(1, fraction));
			this.fill = fill;
			setPreferredSize(new Dimension(120, 8));
			setMaximumSize(new Dimension(Integer.MAX_VALUE, 8));
			setAlignmentX(LEFT_ALIGNMENT);
		}

		@Override
		protected void paintComponent(Graphics g)
		{
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
				RenderingHints.VALUE_ANTIALIAS_ON);
			int w = getWidth();
			int h = getHeight();
			g2.setColor(INSET);
			g2.fillRoundRect(0, 0, w, h, h, h);
			g2.setColor(TRACK);
			g2.drawRoundRect(0, 0, w - 1, h - 1, h, h);
			int fillW = (int) Math.round(w * fraction);
			if (fillW > 0)
			{
				g2.setPaint(new GradientPaint(0, 0,
					RoundedPanel.lighten(fill, 28), 0, h, fill));
				g2.fillRoundRect(0, 0, Math.max(fillW, h), h, h, h);
			}
			g2.dispose();
		}
	}

	/** Gold "28" medallion: Advisor28's mark. */
	static final class Medallion extends JComponent
	{
		private final int size;

		Medallion(int size)
		{
			this.size = size;
			setPreferredSize(new Dimension(size, size));
			setMinimumSize(new Dimension(size, size));
			setMaximumSize(new Dimension(size, size));
		}

		@Override
		protected void paintComponent(Graphics g)
		{
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
				RenderingHints.VALUE_ANTIALIAS_ON);
			int s = Math.min(getWidth(), getHeight());
			// Soft glow, then ring, then face.
			g2.setColor(new Color(GOLD.getRed(), GOLD.getGreen(), GOLD.getBlue(), 42));
			g2.fillOval(0, 0, s, s);
			g2.setPaint(new GradientPaint(0, 0, GOLD_BRIGHT, 0, s, GOLD));
			g2.fillOval(2, 2, s - 4, s - 4);
			g2.setColor(GOLD_DARK);
			g2.fillOval(5, 5, s - 10, s - 10);
			g2.setColor(new Color(0x3A, 0x30, 0x16));
			g2.drawOval(5, 5, s - 10, s - 10);
			g2.setColor(GOLD_BRIGHT);
			g2.setFont(FontManager.getRunescapeBoldFont()
				.deriveFont(size >= 36 ? 15f : 13f));
			String text = "28";
			int tw = g2.getFontMetrics().stringWidth(text);
			int th = g2.getFontMetrics().getAscent();
			g2.drawString(text, (s - tw) / 2, (s + th) / 2 - 1);
			g2.dispose();
		}
	}

	/** Dark inset search field with placeholder text. */
	static final class SearchField extends JTextField
	{
		SearchField()
		{
			setBackground(INSET);
			setForeground(TEXT);
			setCaretColor(GOLD_BRIGHT);
			setFont(FontManager.getRunescapeSmallFont());
			setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(CARD_BORDER),
				BorderFactory.createEmptyBorder(4, 8, 4, 8)));
		}

		@Override
		protected void paintComponent(Graphics g)
		{
			super.paintComponent(g);
			if (getText().isEmpty())
			{
				Graphics2D g2 = (Graphics2D) g.create();
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
					RenderingHints.VALUE_ANTIALIAS_ON);
				g2.setColor(FAINT);
				g2.setFont(FontManager.getRunescapeSmallFont());
				g2.drawString("Search upgrades…", 9,
					getHeight() / 2 + g2.getFontMetrics().getAscent() / 2 - 1);
				g2.dispose();
			}
		}
	}

	/**
	 * Custom-painted winding pathway: a window of upgrade nodes around the
	 * chosen goal, completed stretch in green, chosen goal in gold with a
	 * soft glow, upcoming nodes as muted medallions.
	 */
	static final class PathwayView extends JPanel
	{
		private static final int ROW_H = 52;
		private static final int NODE_R = 12;

		private final List<Engine.Eval> nodes;
		private final String chosenId;
		private final String selectedId;
		private final java.util.function.Consumer<String> onSelect;
		private final List<int[]> centres = new ArrayList<>();
		private int hoverIndex = -1;

		PathwayView(List<Engine.Eval> nodes, String chosenId, String selectedId,
			java.util.function.Consumer<String> onSelect)
		{
			this.nodes = nodes;
			this.chosenId = chosenId;
			this.selectedId = selectedId;
			this.onSelect = onSelect;
			setOpaque(false);
			int height = Math.max(ROW_H, nodes.size() * ROW_H);
			setPreferredSize(new Dimension(205, height));
			setMinimumSize(new Dimension(190, height));
			setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
			setAlignmentX(CENTER_ALIGNMENT);
			setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
			addMouseListener(new MouseAdapter()
			{
				@Override
				public void mouseClicked(MouseEvent e)
				{
					int best = nearest(e);
					if (best >= 0)
					{
						onSelect.accept(nodes.get(best).upgrade.id);
					}
				}

				@Override
				public void mouseExited(MouseEvent e)
				{
					hoverIndex = -1;
					repaint();
				}
			});
			addMouseMotionListener(new MouseAdapter()
			{
				@Override
				public void mouseMoved(MouseEvent e)
				{
					int idx = nearest(e);
					if (idx != hoverIndex)
					{
						hoverIndex = idx;
						repaint();
					}
				}
			});
		}

		private int nearest(MouseEvent e)
		{
			int best = -1;
			double bestDist = Double.MAX_VALUE;
			for (int i = 0; i < centres.size(); i++)
			{
				int[] c = centres.get(i);
				double d = Math.hypot(e.getX() - c[0], e.getY() - c[1]);
				if (d < bestDist)
				{
					bestDist = d;
					best = i;
				}
			}
			return best < nodes.size() ? best : -1;
		}

		@Override
		protected void paintComponent(Graphics g)
		{
			super.paintComponent(g);
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
				RenderingHints.VALUE_ANTIALIAS_ON);
			int width = getWidth();
			centres.clear();
			for (int i = 0; i < nodes.size(); i++)
			{
				int x = 28 + (int) Math.round(15 * Math.sin(i * 1.15));
				int y = i * ROW_H + ROW_H / 2;
				centres.add(new int[]{x, y});
			}
			// Row backings first, so the path draws over them.
			for (int i = 0; i < nodes.size(); i++)
			{
				Engine.Eval e = nodes.get(i);
				int[] c = centres.get(i);
				boolean chosen = e.upgrade.id.equals(chosenId);
				boolean selected = e.upgrade.id.equals(selectedId);
				if (chosen)
				{
					g2.setColor(new Color(GOLD.getRed(), GOLD.getGreen(),
						GOLD.getBlue(), 26));
					g2.fillRoundRect(0, c[1] - ROW_H / 2 + 2, width, ROW_H - 4, 12, 12);
					g2.setColor(GOLD_DARK);
					g2.fillRoundRect(2, c[1] - ROW_H / 2 + 4, width - 4, ROW_H - 8, 10, 10);
					g2.setColor(GOLD);
					g2.drawRoundRect(2, c[1] - ROW_H / 2 + 4, width - 4, ROW_H - 8, 10, 10);
				}
				else if (selected || i == hoverIndex)
				{
					g2.setColor(selected ? INSET : new Color(0x2A, 0x29, 0x26));
					g2.fillRoundRect(2, c[1] - ROW_H / 2 + 4, width - 4, ROW_H - 8, 10, 10);
					g2.setColor(CARD_BORDER);
					g2.drawRoundRect(2, c[1] - ROW_H / 2 + 4, width - 4, ROW_H - 8, 10, 10);
				}
			}
			// Path segments; green where both ends are unlocked, gold into the goal.
			g2.setStroke(new BasicStroke(3.5f, BasicStroke.CAP_ROUND,
				BasicStroke.JOIN_ROUND));
			for (int i = 0; i + 1 < nodes.size(); i++)
			{
				boolean done = nodes.get(i).unlocked && nodes.get(i + 1).unlocked;
				boolean intoGoal = nodes.get(i + 1).upgrade.id.equals(chosenId);
				g2.setColor(done ? GREEN : intoGoal ? GOLD : TRACK);
				int[] a = centres.get(i);
				int[] b = centres.get(i + 1);
				g2.drawLine(a[0], a[1], b[0], b[1]);
			}
			g2.setStroke(new BasicStroke(1f));
			Font bold = FontManager.getRunescapeBoldFont();
			Font small = FontManager.getRunescapeSmallFont();
			for (int i = 0; i < nodes.size(); i++)
			{
				Engine.Eval e = nodes.get(i);
				int[] c = centres.get(i);
				boolean chosen = e.upgrade.id.equals(chosenId);
				int r = chosen ? NODE_R + 2 : NODE_R;

				// Medallion: shadow, gradient face, ring.
				g2.setColor(new Color(0, 0, 0, 90));
				g2.fillOval(c[0] - r, c[1] - r + 2, r * 2, r * 2);
				if (chosen)
				{
					g2.setColor(new Color(GOLD.getRed(), GOLD.getGreen(),
						GOLD.getBlue(), 55));
					g2.fillOval(c[0] - r - 5, c[1] - r - 5, (r + 5) * 2, (r + 5) * 2);
				}
				Color faceTop = e.unlocked ? new Color(0x96, 0xD8, 0x6B)
					: chosen ? GOLD_BRIGHT : new Color(0x44, 0x42, 0x3C);
				Color faceBottom = e.unlocked ? GREEN
					: chosen ? GOLD : new Color(0x2E, 0x2C, 0x28);
				g2.setPaint(new GradientPaint(c[0], c[1] - r, faceTop,
					c[0], c[1] + r, faceBottom));
				g2.fillOval(c[0] - r, c[1] - r, r * 2, r * 2);
				g2.setColor(e.unlocked ? GREEN_DARK : chosen ? GOLD_DARK : CARD_BORDER);
				g2.drawOval(c[0] - r, c[1] - r, r * 2, r * 2);
				g2.setColor(e.unlocked || chosen ? new Color(0x16, 0x20, 0x0C) : MUTED);
				g2.setFont(bold);
				String glyph = e.unlocked ? "✓" : chosen ? "▶" : String.valueOf(e.index + 1);
				int gw = g2.getFontMetrics().stringWidth(glyph);
				g2.drawString(glyph, c[0] - gw / 2, c[1] + 4);

				int textX = 54;
				g2.setColor(e.unlocked ? MUTED : TEXT);
				g2.setFont(bold.deriveFont(12f));
				// Title sits high, subtitle low: no overlap on two-line titles.
				drawWrapped(g2, e.upgrade.title, textX,
					c[1] - 9, width - textX - 6, 2);
				g2.setFont(small);
				if (chosen)
				{
					g2.setColor(GOLD_BRIGHT);
					g2.drawString("your goal", textX, c[1] + 16);
				}
				else if (!e.unlocked)
				{
					g2.setColor(FAINT);
					g2.drawString(e.upgrade.category.label, textX, c[1] + 16);
				}
			}
			g2.dispose();
		}

		/** Draws up to maxLines wrapped lines; returns lines drawn. */
		private static int drawWrapped(Graphics2D g2, String text, int x, int y,
			int maxWidth, int maxLines)
		{
			String[] words = text.split(" ");
			StringBuilder line = new StringBuilder();
			int lines = 0;
			int lineY = y;
			for (String word : words)
			{
				// Break single words wider than the column (e.g. "accumulator").
				while (g2.getFontMetrics().stringWidth(word) > maxWidth
					&& word.length() > 1)
				{
					int cut = word.length() - 1;
					while (cut > 1 && g2.getFontMetrics()
						.stringWidth(word.substring(0, cut)) > maxWidth)
					{
						cut--;
					}
					String head = word.substring(0, cut);
					word = word.substring(cut);
					String joined = line.length() == 0 ? head : line + " " + head;
					if (g2.getFontMetrics().stringWidth(joined) <= maxWidth)
					{
						g2.drawString(joined, x, lineY);
					}
					else
					{
						g2.drawString(line.toString(), x, lineY);
						lines++;
						if (lines >= maxLines)
						{
							return lines;
						}
						lineY += 12;
						g2.drawString(head, x, lineY);
					}
					lines++;
					if (lines >= maxLines)
					{
						return lines;
					}
					lineY += 12;
					line = new StringBuilder();
				}
				String candidate = line.length() == 0 ? word : line + " " + word;
				if (g2.getFontMetrics().stringWidth(candidate) > maxWidth
					&& line.length() > 0)
				{
					g2.drawString(line.toString(), x, lineY);
					lines++;
					if (lines >= maxLines)
					{
						return lines;
					}
					lineY += 12;
					line = new StringBuilder(word);
				}
				else
				{
					line = new StringBuilder(candidate);
				}
			}
			if (line.length() > 0 && lines < maxLines)
			{
				g2.drawString(line.toString(), x, lineY);
				lines++;
			}
			return lines;
		}
	}
}
