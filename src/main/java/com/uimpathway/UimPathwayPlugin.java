package com.uimpathway;

import com.google.inject.Provides;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.Quest;
import net.runelite.api.QuestState;
import net.runelite.api.Skill;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.StatChanged;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.ui.overlay.OverlayManager;

/**
 * UIM Pathway: a minimal current-goal overlay (goal, live progress, ETA)
 * driven by a 190-goal Ultimate Ironman pathway, with the explanation,
 * smaller steps and "can do now" checker in the sidebar panel.
 *
 * Read-only: no automation, no input, no network calls. Completion is read
 * from live game state (skills, quests, diary varbits, quest points, total
 * level); item/other goals are ticked manually and saved per account.
 */
@Slf4j
@PluginDescriptor(
	name = "UIM Pathway",
	description = "Current-goal overlay with live ETA and a pathway panel for Ultimate Ironman progression",
	tags = {"uim", "ultimate ironman", "goals", "pathway", "overlay", "eta"}
)
public class UimPathwayPlugin extends Plugin
{
	private static final String CONFIG_GROUP = "uim-pathway";
	private static final String KEY_MANUAL_TICKS = "manualTicks";
	private static final String KEY_RATE_PREFIX = "rate_";

	@Inject
	private Client client;

	@Inject
	private UimPathwayConfig config;

	@Inject
	private ConfigManager configManager;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private ClientToolbar clientToolbar;

	private final AccountSnapshot snapshot = new AccountSnapshot();
	private final EtaEstimator eta = new EtaEstimator();
	private volatile List<GoalEngine.Evaluation> evaluations = new ArrayList<>();
	private CurrentGoalOverlay overlay;
	private UimPathwayPanel panel;
	private NavigationButton navButton;
	private int tickCount;

	@Override
	protected void startUp()
	{
		overlay = new CurrentGoalOverlay(this, config);
		overlayManager.add(overlay);

		panel = new UimPathwayPanel(this, this::toggleManual);
		navButton = NavigationButton.builder()
			.tooltip("UIM Pathway")
			.icon(icon())
			.priority(7)
			.panel(panel)
			.build();
		clientToolbar.addNavigation(navButton);
		log.debug("UIM Pathway started");
	}

	@Override
	protected void shutDown()
	{
		overlayManager.remove(overlay);
		clientToolbar.removeNavigation(navButton);
		evaluations = new ArrayList<>();
		snapshot.loggedIn = false;
	}

	@Provides
	UimPathwayConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(UimPathwayConfig.class);
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		if (event.getGameState() == GameState.LOGGED_IN)
		{
			eta.resetSession();
			loadSavedState();
			refreshSnapshot();
		}
		else if (event.getGameState() == GameState.LOGIN_SCREEN)
		{
			snapshot.loggedIn = false;
			panel.refresh();
		}
	}

	@Subscribe
	public void onStatChanged(StatChanged event)
	{
		eta.onXp(event.getSkill(), event.getXp(), System.currentTimeMillis());
		saveLearnedRate(event.getSkill());
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		if (client.getGameState() != GameState.LOGGED_IN)
		{
			return;
		}
		refreshSnapshot();
		// ETA updates constantly: re-smooth the rate every tick.
		GoalEngine.Evaluation current = currentEvaluation();
		if (current != null)
		{
			for (PathwayGoal.Target t : current.goal.targets)
			{
				eta.rate(t.skill);
			}
		}
		if (++tickCount % 4 == 0)
		{
			panel.refresh();
		}
	}

	private void refreshSnapshot()
	{
		snapshot.loggedIn = true;
		for (Skill skill : Skill.values())
		{
			if (!"OVERALL".equals(skill.name()))
			{
				snapshot.xp.put(skill, client.getSkillExperience(skill));
				eta.onXp(skill, client.getSkillExperience(skill), System.currentTimeMillis());
			}
		}
		snapshot.totalLevel = client.getTotalLevel();
		snapshot.questPoints = client.getVarpValue(VarPlayerID.QP);

		snapshot.finishedQuests.clear();
		snapshot.completedDiaryVarbits.clear();
		for (PathwayGoal goal : PathwayData.GOALS)
		{
			for (Quest quest : goal.quests)
			{
				if (quest.getState(client) == QuestState.FINISHED)
				{
					snapshot.finishedQuests.add(quest);
				}
			}
			for (PathwayGoal.Req req : goal.reqs)
			{
				if (req.quest != null && req.quest.getState(client) == QuestState.FINISHED)
				{
					snapshot.finishedQuests.add(req.quest);
				}
			}
			if (goal.diaryVarbit >= 0 && client.getVarbitValue(goal.diaryVarbit) > 0)
			{
				snapshot.completedDiaryVarbits.add(goal.diaryVarbit);
			}
		}

		evaluations = GoalEngine.evaluateAll(PathwayData.GOALS, snapshot);
		seedEtaForCurrent();
	}

	private void seedEtaForCurrent()
	{
		GoalEngine.Evaluation current = currentEvaluation();
		if (current == null)
		{
			return;
		}
		for (PathwayGoal.Target t : current.goal.targets)
		{
			eta.seed(t.skill, t.typicalXpPerHour, savedRate(t.skill));
		}
	}

	// --- state shared with overlay/panel ---

	boolean isLoggedIn()
	{
		return snapshot.loggedIn;
	}

	List<GoalEngine.Evaluation> evaluations()
	{
		return evaluations;
	}

	GoalEngine.Evaluation currentEvaluation()
	{
		return GoalEngine.currentGoal(evaluations);
	}

	boolean isManuallyTicked(PathwayGoal goal)
	{
		return snapshot.manualTicks.contains(goal.id);
	}

	/** ETA line for the overlay/panel, or null for non-XP goals. */
	String currentEta(GoalEngine.Evaluation current)
	{
		if (current == null || current.goal.targets.isEmpty() || current.xpRemaining <= 0)
		{
			return null;
		}
		// Multi-skill goals: time is driven by the slowest remaining target.
		double hours = 0;
		double slowestRate = 0;
		for (PathwayGoal.Target t : current.goal.targets)
		{
			long left = Math.max(0L,
				(long) net.runelite.api.Experience.getXpForLevel(t.level) - snapshot.xp(t.skill));
			if (left <= 0)
			{
				continue;
			}
			double rate = eta.rate(t.skill);
			if (rate <= 0)
			{
				rate = t.typicalXpPerHour;
			}
			hours = Math.max(hours, left / rate);
			slowestRate = rate;
		}
		if (hours <= 0)
		{
			return null;
		}
		return EtaEstimator.formatEta(Math.round(hours * slowestRate), slowestRate);
	}

	String etaBasis(GoalEngine.Evaluation current)
	{
		if (current == null || current.goal.targets.isEmpty())
		{
			return "";
		}
		PathwayGoal.Target first = current.goal.targets.get(0);
		return eta.basis(first.skill) + " (" + EtaEstimator.formatRate(eta.rate(first.skill)) + " XP/h)";
	}

	String panelSignature()
	{
		StringBuilder sb = new StringBuilder();
		sb.append(snapshot.loggedIn).append('|').append(snapshot.totalLevel)
			.append('|').append(snapshot.questPoints).append('|')
			.append(new TreeSet<>(snapshot.manualTicks));
		GoalEngine.Evaluation current = currentEvaluation();
		if (current != null)
		{
			sb.append('|').append(current.goal.id).append('|').append(current.progress)
				.append('|').append(currentEta(current));
		}
		return sb.toString();
	}

	// --- persistence (per RuneScape account profile) ---

	private void toggleManual(PathwayGoal goal)
	{
		if (!snapshot.manualTicks.remove(goal.id))
		{
			snapshot.manualTicks.add(goal.id);
		}
		saveManualTicks();
		refreshSnapshot();
		panel.refresh();
	}

	private void loadSavedState()
	{
		snapshot.manualTicks.clear();
		String saved = configManager.getRSProfileConfiguration(CONFIG_GROUP, KEY_MANUAL_TICKS);
		if (saved != null && !saved.isEmpty())
		{
			for (String part : saved.split(","))
			{
				try
				{
					snapshot.manualTicks.add(Integer.parseInt(part.trim()));
				}
				catch (NumberFormatException ignored)
				{
					// skip corrupt entry
				}
			}
		}
	}

	private void saveManualTicks()
	{
		Set<Integer> sorted = new TreeSet<>(snapshot.manualTicks);
		StringBuilder sb = new StringBuilder();
		for (Integer id : sorted)
		{
			if (sb.length() > 0)
			{
				sb.append(',');
			}
			sb.append(id);
		}
		configManager.setRSProfileConfiguration(CONFIG_GROUP, KEY_MANUAL_TICKS, sb.toString());
	}

	private double savedRate(Skill skill)
	{
		String saved = configManager.getRSProfileConfiguration(CONFIG_GROUP, KEY_RATE_PREFIX + skill.name());
		if (saved == null)
		{
			return 0;
		}
		try
		{
			return Double.parseDouble(saved);
		}
		catch (NumberFormatException e)
		{
			return 0;
		}
	}

	private void saveLearnedRate(Skill skill)
	{
		// Persist the learned rate once the session sample is meaningful, so the
		// next login starts from the player's real rate instead of the typical one.
		if (eta.sessionXp(skill) >= 5_000 && eta.liveRate(skill) > 0)
		{
			configManager.setRSProfileConfiguration(CONFIG_GROUP,
				KEY_RATE_PREFIX + skill.name(), String.valueOf(Math.round(eta.liveRate(skill))));
		}
	}

	private static BufferedImage icon()
	{
		BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = image.createGraphics();
		g.setColor(new Color(0x3A, 0x2E, 0x1A));
		g.fillRect(0, 0, 16, 16);
		g.setColor(new Color(0xFF, 0xD7, 0x5C));
		g.drawLine(2, 13, 6, 9);
		g.drawLine(6, 9, 9, 11);
		g.drawLine(9, 11, 13, 4);
		g.fillOval(1, 12, 3, 3);
		g.fillOval(12, 2, 3, 3);
		g.dispose();
		return image;
	}
}
