package com.uimpathway;

import com.google.inject.Provides;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Actor;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.InventoryID;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.NPC;
import net.runelite.api.Quest;
import net.runelite.api.QuestState;
import net.runelite.api.Skill;
import net.runelite.api.events.ActorDeath;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.ItemContainerChanged;
import net.runelite.api.events.ItemSpawned;
import net.runelite.api.events.GameObjectDespawned;
import net.runelite.api.events.GameObjectSpawned;
import net.runelite.api.events.ItemDespawned;
import net.runelite.api.events.NpcDespawned;
import net.runelite.api.events.MenuOptionClicked;
import net.runelite.api.events.NpcSpawned;
import net.runelite.api.events.StatChanged;
import net.runelite.api.Tile;
import net.runelite.api.TileItem;
import net.runelite.api.TileObject;
import net.runelite.api.coords.WorldPoint;
import net.runelite.client.game.ItemManager;
import net.runelite.client.ui.overlay.worldmap.WorldMapPoint;
import net.runelite.client.ui.overlay.worldmap.WorldMapPointManager;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.ui.overlay.OverlayManager;

/**
 * UIM Pathway: a companion for Ultimate Ironman accounts, fresh to max cape.
 * The plan is built around the big upgrades; what you already have is
 * detected from your account, you choose your current goal, and the overlay
 * counts whatever that goal counts (XP/laps, GP, KC, drops) with a live ETA.
 * "Ask Advisor28" gives one best next upgrade with unlock-chain reasoning.
 *
 * Read-only: no automation, no input simulation, no network calls.
 */
@Slf4j
@PluginDescriptor(
	name = "UIM Pathway",
	description = "Ultimate Ironman companion: upgrade pathway, chosen-goal counter overlay with live ETA, and on-demand Advisor28 next-goal advice",
	tags = {"uim", "ultimate ironman", "goals", "pathway", "overlay", "eta", "advisor28", "companion"}
)
public class UimPathwayPlugin extends Plugin
{
	private static final String CONFIG_GROUP = "uim-pathway";
	private static final String KEY_OVERRIDES = "ownedOverrides";
	private static final String KEY_CHOSEN = "chosenGoal";
	private static final String KEY_SHOW_UNLOCKED = "showUnlocked";
	private static final String KEY_RATE_PREFIX = "rate2_";
	private static final String KEY_SEEN_ITEMS = "seenItems";
	private static final Pattern KC_PATTERN = Pattern.compile(
		"Your (?:completed )?(.+?) (?:kill )?count is:? ([\\d,]+)");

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

	private final AccountState state = new AccountState();
	private final GoalCounter counter = new GoalCounter();
	private volatile List<Engine.Eval> evaluations = new ArrayList<>();
	private String chosenGoalId;
	private boolean showUnlocked = true;
	@Inject
	private WorldMapPointManager worldMapPointManager;

	@Inject
	private ItemManager itemManager;

	private final DeathTracker deathTracker = new DeathTracker();
	private final Repeatables repeatables = new Repeatables();
	private Map<Integer, Long> lastCarriedValues = new HashMap<>();

	@Inject
	private HighlightOverlay highlightOverlay;

	@Inject
	private GuideItemOverlay guideItemOverlay;

	private CurrentGoalOverlay overlay;
	// "?" guide state: highlights/juggling exist only while a guide is open.
	private String guideUpgradeId;
	private int guideStepIndex;
	private WorldPoint bringMeThereTarget;
	private WorldMapPoint worldMapPoint;
	private final Set<NPC> trackedNpcs = new HashSet<>();
	private final Set<TileObject> trackedObjects = new HashSet<>();
	private final Map<Tile, List<TileItem>> trackedGroundItems = new HashMap<>();
	private UimPathwayPanel panel;
	private NavigationButton navButton;
	private int tickCount;
	private long lastKillCountedAt;
	/** Item ids ever seen in possession; latched so STASH/costume-room gear stays owned. */
	private final Set<Integer> seenItems = new HashSet<>();

	@Override
	protected void startUp()
	{
		overlay = new CurrentGoalOverlay(this, config);
		overlayManager.add(overlay);
		overlayManager.add(highlightOverlay);
		overlayManager.add(guideItemOverlay);
		panel = new UimPathwayPanel(this);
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
		overlayManager.remove(highlightOverlay);
		overlayManager.remove(guideItemOverlay);
		clearBringMeThere();
		clientToolbar.removeNavigation(navButton);
		evaluations = new ArrayList<>();
		state.loggedIn = false;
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
			loadSavedState();
			refreshState();
			Engine.Eval chosen = chosenEval();
			if (chosen != null)
			{
				counter.setGoal(chosen.upgrade, savedRate(chosen.upgrade),
					System.currentTimeMillis());
			}
			panel.forceRefresh();
		}
		else if (event.getGameState() == GameState.LOGIN_SCREEN)
		{
			state.loggedIn = false;
			panel.forceRefresh();
		}
	}

	@Subscribe
	public void onStatChanged(StatChanged event)
	{
		counter.onXp(event.getSkill(), event.getXp(), System.currentTimeMillis());
		saveLearnedRate();
	}

	@Subscribe
	public void onItemContainerChanged(ItemContainerChanged event)
	{
		if (event.getContainerId() == InventoryID.INVENTORY.getId()
			|| event.getContainerId() == InventoryID.EQUIPMENT.getId())
		{
			refreshItems();
			for (Item item : event.getItemContainer().getItems())
			{
				if (item != null && item.getId() > 0)
				{
					counter.onItem(item.getId());
				}
			}
		}
	}

	@Subscribe
	public void onItemSpawned(ItemSpawned event)
	{
		// Ground loot counts for drop goals: the drop has landed.
		counter.onItem(event.getItem().getId());
		trackedGroundItems.computeIfAbsent(event.getTile(), t -> new ArrayList<>())
			.add(event.getItem());
	}

	@Subscribe
	public void onActorDeath(ActorDeath event)
	{
		Actor actor = event.getActor();
		if (actor == client.getLocalPlayer())
		{
			WorldPoint here = actor.getWorldLocation();
			DeathTracker.AtRisk risk = DeathTracker.atRisk(lastCarriedValues, keepCount());
			deathTracker.recordDeath(here, risk.lostItemIds, System.currentTimeMillis());
			panel.forceRefresh();
			return;
		}
		if (actor instanceof NPC)
		{
			countKill(((NPC) actor).getName());
		}
	}

	@Subscribe
	public void onMenuOptionClicked(MenuOptionClicked event)
	{
		String option = event.getMenuOption();
		String target = event.getMenuTarget() == null ? ""
			: event.getMenuTarget().replaceAll("<[^>]*>", "");
		long now = System.currentTimeMillis();
		if (target.toLowerCase().contains("birdhouse")
			&& (option.equalsIgnoreCase("Empty") || option.equalsIgnoreCase("Check")))
		{
			repeatables.lastBirdhouseMs = now;
			saveRepeatables();
		}
		if (target.toLowerCase().contains("herb patch")
			&& option.equalsIgnoreCase("Pick"))
		{
			repeatables.lastHerbHarvestMs = now;
			saveRepeatables();
		}
	}

	@Subscribe
	public void onChatMessage(ChatMessage event)
	{
		if (event.getType() != ChatMessageType.GAMEMESSAGE
			&& event.getType() != ChatMessageType.SPAM)
		{
			return;
		}
		Matcher matcher = KC_PATTERN.matcher(event.getMessage());
		if (matcher.find())
		{
			countKill(matcher.group(1));
		}
	}

	/** Count a kill once even when both death and KC chat report it. */
	private void countKill(String npcName)
	{
		long now = System.currentTimeMillis();
		if (now - lastKillCountedAt < 4_000L)
		{
			return;
		}
		if (counter.onKill(npcName, now))
		{
			lastKillCountedAt = now;
		}
	}

	@Subscribe
	public void onNpcSpawned(NpcSpawned event)
	{
		trackedNpcs.add(event.getNpc());
	}

	@Subscribe
	public void onNpcDespawned(NpcDespawned event)
	{
		trackedNpcs.remove(event.getNpc());
	}

	@Subscribe
	public void onGameObjectSpawned(GameObjectSpawned event)
	{
		trackedObjects.add(event.getGameObject());
	}

	@Subscribe
	public void onGameObjectDespawned(GameObjectDespawned event)
	{
		trackedObjects.remove(event.getGameObject());
	}

	@Subscribe
	public void onItemDespawned(ItemDespawned event)
	{
		List<TileItem> items = trackedGroundItems.get(event.getTile());
		if (items != null)
		{
			items.remove(event.getItem());
			if (items.isEmpty())
			{
				trackedGroundItems.remove(event.getTile());
			}
		}
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		if (client.getGameState() != GameState.LOGGED_IN)
		{
			return;
		}
		refreshState();
		checkChosenCompletion();
		checkGuideProgress();
		// Keep the ETA live: re-smooth the rate every tick.
		counter.currentRate();
		if (++tickCount % 2 == 0)
		{
			panel.refresh();
		}
	}

	private void refreshState()
	{
		state.loggedIn = true;
		for (Skill skill : Skill.values())
		{
			if (!"OVERALL".equals(skill.name()))
			{
				state.xp.put(skill, client.getSkillExperience(skill));
			}
		}
		state.totalLevel = client.getTotalLevel();
		state.questPoints = client.getVarpValue(VarPlayerID.QP);

		state.finishedQuests.clear();
		state.diaryVarbits.clear();
		state.varbits.clear();
		Set<Quest> questsToCheck = new HashSet<>();
		for (Upgrade u : UpgradeData.UPGRADES)
		{
			if (u.detectQuest != null)
			{
				questsToCheck.add(u.detectQuest);
			}
			questsToCheck.addAll(u.questReqs);
			if (u.detectDiaryVarbit >= 0
				&& client.getVarbitValue(u.detectDiaryVarbit) > 0)
			{
				state.diaryVarbits.add(u.detectDiaryVarbit);
			}
			if (u.detectVarbit >= 0)
			{
				state.varbits.put(u.detectVarbit, client.getVarbitValue(u.detectVarbit));
			}
		}
		state.varbits.put(net.runelite.api.gameval.VarbitID.FAIRYRING_PERMISSION,
			client.getVarbitValue(net.runelite.api.gameval.VarbitID.FAIRYRING_PERMISSION));
		for (int varbit : GuideData.targetVarbits())
		{
			state.varbits.put(varbit, client.getVarbitValue(varbit));
		}
		for (Quest quest : questsToCheck)
		{
			if (quest.getState(client) == QuestState.FINISHED)
			{
				state.finishedQuests.add(quest);
			}
		}

		refreshItems();
		evaluations = Engine.evaluateAll(UpgradeData.UPGRADES, state);
	}

	private void refreshItems()
	{
		state.items.clear();
		state.itemCounts.clear();
		long coins = 0;
		int free = 28;
		ItemContainer inventory = client.getItemContainer(InventoryID.INVENTORY);
		if (inventory != null)
		{
			free = 0;
			for (Item item : inventory.getItems())
			{
				if (item == null || item.getId() <= 0)
				{
					free++;
					continue;
				}
				state.items.add(item.getId());
				state.itemCounts.merge(item.getId(), item.getQuantity(), Integer::sum);
				if (item.getId() == net.runelite.api.ItemID.COINS_995)
				{
					coins += item.getQuantity();
				}
			}
		}
		ItemContainer equipment = client.getItemContainer(InventoryID.EQUIPMENT);
		if (equipment != null)
		{
			for (Item item : equipment.getItems())
			{
				if (item != null && item.getId() > 0)
				{
					state.items.add(item.getId());
					state.itemCounts.merge(item.getId(), item.getQuantity(), Integer::sum);
				}
			}
		}
		// Looting bag contents are readable while its interface is open.
		Widget bag = client.getWidget(InterfaceID.WILDERNESS_LOOTINGBAG, 0);
		if (bag != null && !bag.isHidden())
		{
			collectWidgetItems(bag);
		}
		// Latch detection items once seen: on a UIM most gear lives in a
		// STASH unit, costume room or deathpile, invisible to the client.
		boolean newSeen = false;
		for (Upgrade u : UpgradeData.UPGRADES)
		{
			for (int itemId : u.detectItems)
			{
				if (state.items.contains(itemId) && seenItems.add(itemId))
				{
					newSeen = true;
				}
			}
		}
		state.items.addAll(seenItems);
		if (newSeen)
		{
			saveSeenItems();
		}
		state.coins = coins;
		state.freeSlots = free;
		counter.onCoins(coins, System.currentTimeMillis());
		lastCarriedValues = carriedValues();
	}

	private void collectWidgetItems(Widget widget)
	{
		if (widget.getItemId() > 0)
		{
			state.items.add(widget.getItemId());
			counter.onItem(widget.getItemId());
		}
		Widget[] children = widget.getDynamicChildren();
		if (children != null)
		{
			for (Widget child : children)
			{
				collectWidgetItems(child);
			}
		}
		children = widget.getStaticChildren();
		if (children != null)
		{
			for (Widget child : children)
			{
				collectWidgetItems(child);
			}
		}
		children = widget.getNestedChildren();
		if (children != null)
		{
			for (Widget child : children)
			{
				collectWidgetItems(child);
			}
		}
	}

	// --- state shared with overlay/panel ---

	boolean isLoggedIn()
	{
		return state.loggedIn;
	}

	AccountState state()
	{
		return state;
	}

	GoalCounter counter()
	{
		return counter;
	}

	List<Engine.Eval> evaluations()
	{
		return evaluations;
	}

	boolean showUnlocked()
	{
		return showUnlocked;
	}

	/** The player's chosen goal; before first choice, the pathway frontier. */
	Engine.Eval chosenEval()
	{
		if (chosenGoalId != null)
		{
			for (Engine.Eval e : evaluations)
			{
				if (e.upgrade.id.equals(chosenGoalId))
				{
					return e;
				}
			}
		}
		return Engine.frontier(evaluations);
	}

	void setChosenGoal(Upgrade upgrade)
	{
		chosenGoalId = upgrade.id;
		configManager.setRSProfileConfiguration(CONFIG_GROUP, KEY_CHOSEN, chosenGoalId);
		counter.setGoal(upgrade, savedRate(upgrade), System.currentTimeMillis());
		// Prime the counter baselines so the first delta is real.
		if (upgrade.counterSkill != null)
		{
			counter.onXp(upgrade.counterSkill, state.xp(upgrade.counterSkill),
				System.currentTimeMillis());
		}
		counter.onCoins(state.coins, System.currentTimeMillis());
		panel.forceRefresh();
	}

	void setOwned(Upgrade upgrade, boolean owned)
	{
		state.overrides.put(upgrade.id, owned);
		saveOverrides();
		refreshState();
		panel.forceRefresh();
	}

	void setShowUnlocked(boolean show)
	{
		showUnlocked = show;
		configManager.setRSProfileConfiguration(CONFIG_GROUP, KEY_SHOW_UNLOCKED,
			String.valueOf(show));
		panel.forceRefresh();
	}

	Advisor28.Answer askAdvisor28()
	{
		return Advisor28.recommend(UpgradeData.UPGRADES, evaluations, state,
			repeatables, System.currentTimeMillis());
	}

	// --- "?" guide (on demand only) ---

	void openGuide(Upgrade upgrade)
	{
		guideUpgradeId = upgrade.id;
		guideStepIndex = 0;
		// Auto-advance past steps already satisfied.
		List<GuideStep> steps = guideSteps();
		while (guideStepIndex < steps.size() && steps.get(guideStepIndex).isComplete(state))
		{
			guideStepIndex++;
		}
		if (guideStepIndex >= steps.size())
		{
			guideStepIndex = Math.max(0, steps.size() - 1);
		}
		panel.forceRefresh();
	}

	void closeGuide()
	{
		guideUpgradeId = null;
		guideStepIndex = 0;
		clearBringMeThere();
		panel.forceRefresh();
	}

	String guideUpgradeId()
	{
		return guideUpgradeId;
	}

	int guideStepIndex()
	{
		return guideStepIndex;
	}

	List<GuideStep> guideSteps()
	{
		if (guideUpgradeId == null)
		{
			return new ArrayList<>();
		}
		for (Engine.Eval e : evaluations)
		{
			if (e.upgrade.id.equals(guideUpgradeId))
			{
				return GuideData.guideFor(e.upgrade, e, state);
			}
		}
		return new ArrayList<>();
	}

	GuideStep currentGuideStep()
	{
		List<GuideStep> steps = guideSteps();
		if (guideUpgradeId == null || guideStepIndex >= steps.size())
		{
			return null;
		}
		return steps.get(guideStepIndex);
	}

	void setGuideStep(int index)
	{
		guideStepIndex = Math.max(0, Math.min(index, guideSteps().size() - 1));
		clearBringMeThere();
		panel.forceRefresh();
	}

	private void checkGuideProgress()
	{
		GuideStep step = currentGuideStep();
		if (step == null)
		{
			return;
		}
		if (bringMeThereTarget != null && client.getLocalPlayer() != null)
		{
			WorldPoint here = client.getLocalPlayer().getWorldLocation();
			if (here != null && here.distanceTo(bringMeThereTarget) <= 3)
			{
				clearBringMeThere();
				if (guideStepIndex < guideSteps().size() - 1)
				{
					guideStepIndex++;
				}
				panel.forceRefresh();
				return;
			}
		}
		if (step.isComplete(state) && guideStepIndex < guideSteps().size() - 1)
		{
			guideStepIndex++;
			clearBringMeThere();
			panel.forceRefresh();
		}
	}

	/** Hint arrow + world map marker to the current step's destination. */
	void bringMeThere()
	{
		GuideStep step = currentGuideStep();
		if (step == null || step.destination == null)
		{
			return;
		}
		clearBringMeThere();
		bringMeThereTarget = step.destination;
		client.setHintArrow(step.destination);
		worldMapPoint = new WorldMapPoint(step.destination, icon());
		worldMapPoint.setName(step.destinationName == null
			? "UIM Pathway" : step.destinationName);
		worldMapPoint.setTooltip(step.destinationName);
		worldMapPoint.setSnapToEdge(true);
		worldMapPoint.setJumpOnClick(true);
		worldMapPointManager.add(worldMapPoint);
		panel.forceRefresh();
	}

	void clearBringMeThere()
	{
		bringMeThereTarget = null;
		if (client != null && client.hasHintArrow())
		{
			client.clearHintArrow();
		}
		if (worldMapPoint != null)
		{
			worldMapPointManager.remove(worldMapPoint);
			worldMapPoint = null;
		}
	}

	WorldPoint bringMeThereTarget()
	{
		return bringMeThereTarget;
	}

	/** Distance/direction line for the panel while travelling. */
	String travelLine()
	{
		if (bringMeThereTarget == null || client.getLocalPlayer() == null)
		{
			return null;
		}
		WorldPoint here = client.getLocalPlayer().getWorldLocation();
		if (here == null)
		{
			return null;
		}
		int dx = bringMeThereTarget.getX() - here.getX();
		int dy = bringMeThereTarget.getY() - here.getY();
		int distance = here.distanceTo(bringMeThereTarget);
		String ns = dy > 2 ? "north" : dy < -2 ? "south" : "";
		String ew = dx > 2 ? "east" : dx < -2 ? "west" : "";
		String direction = (ns + (ns.isEmpty() || ew.isEmpty() ? "" : "-") + ew);
		GuideStep step = currentGuideStep();
		String name = step != null && step.destinationName != null
			? step.destinationName : "destination";
		return distance + " tiles" + (direction.isEmpty() ? "" : " " + direction)
			+ " to " + name;
	}

	Set<NPC> trackedNpcs()
	{
		return trackedNpcs;
	}

	Set<TileObject> trackedObjects()
	{
		return trackedObjects;
	}

	Map<Tile, List<TileItem>> trackedGroundItems()
	{
		return trackedGroundItems;
	}

	/** Live inventory stacks for the juggling advisor (guide-only). */
	Map<Integer, Integer> inventoryStacks()
	{
		Map<Integer, Integer> stacks = new HashMap<>();
		ItemContainer inventory = client.getItemContainer(InventoryID.INVENTORY);
		if (inventory != null)
		{
			for (Item item : inventory.getItems())
			{
				if (item != null && item.getId() > 0)
				{
					stacks.merge(item.getId(), item.getQuantity(), Integer::sum);
				}
			}
		}
		return stacks;
	}

	/**
	 * Item ids the juggling advisor says to drop for the open guide step
	 * (orange = drop to juggle). Empty when no guide/step needs juggling.
	 */
	java.util.Set<Integer> currentJuggleDropItemIds()
	{
		GuideStep step = currentGuideStep();
		if (step == null || step.freeSlotsNeeded <= 0)
		{
			return java.util.Collections.emptySet();
		}
		java.util.Set<Integer> protectedIds = new java.util.HashSet<>();
		for (int id : step.highlightItems)
		{
			protectedIds.add(id);
		}
		if (step.supplyItem > 0)
		{
			protectedIds.add(step.supplyItem);
		}
		Map<Integer, Integer> inventory = inventoryStacks();
		Map<Integer, String> names = new HashMap<>();
		for (Integer id : inventory.keySet())
		{
			names.put(id, itemName(id));
		}
		JuggleAdvisor.Plan plan = JuggleAdvisor.plan(inventory, state.freeSlots,
			step.freeSlotsNeeded,
			step.processAction == null ? "do the step" : step.processAction,
			protectedIds, names);
		return plan.needed
			? new java.util.HashSet<>(plan.dropItemIds)
			: java.util.Collections.emptySet();
	}

	String itemName(int itemId)
	{
		net.runelite.api.ItemComposition composition = client.getItemDefinition(itemId);
		return composition == null ? "item " + itemId : composition.getName();
	}

	// --- death risk, repeatables, auto-advance ---

	int keepCount()
	{
		return client.getVarbitValue(net.runelite.api.gameval.VarbitID.PRAYER_PROTECTITEM) > 0
			? 4 : 3;
	}

	/** Carried stack values (inventory + equipment) for the at-risk estimate. */
	Map<Integer, Long> carriedValues()
	{
		Map<Integer, Long> values = new HashMap<>();
		for (InventoryID containerId : new InventoryID[]{InventoryID.INVENTORY, InventoryID.EQUIPMENT})
		{
			ItemContainer container = client.getItemContainer(containerId);
			if (container == null)
			{
				continue;
			}
			for (Item item : container.getItems())
			{
				if (item != null && item.getId() > 0)
				{
					long price = itemManager.getItemPrice(item.getId());
					values.merge(item.getId(), price * item.getQuantity(), Long::sum);
				}
			}
		}
		return values;
	}

	DeathTracker.AtRisk currentAtRisk()
	{
		return DeathTracker.atRisk(lastCarriedValues, keepCount());
	}

	DeathTracker deathTracker()
	{
		return deathTracker;
	}

	Repeatables repeatables()
	{
		return repeatables;
	}

	/** Hint arrow back to the death pile. */
	void bringMeToDeathPile()
	{
		DeathTracker.DeathPile pile = deathTracker.lastPile();
		if (pile == null || pile.location == null)
		{
			return;
		}
		clearBringMeThere();
		bringMeThereTarget = pile.location;
		client.setHintArrow(pile.location);
		worldMapPoint = new WorldMapPoint(pile.location, icon());
		worldMapPoint.setName("Death pile");
		worldMapPoint.setSnapToEdge(true);
		worldMapPoint.setJumpOnClick(true);
		worldMapPointManager.add(worldMapPoint);
		panel.forceRefresh();
	}

	private void saveRepeatables()
	{
		configManager.setRSProfileConfiguration(CONFIG_GROUP, "lastBirdhouseMs",
			String.valueOf(repeatables.lastBirdhouseMs));
		configManager.setRSProfileConfiguration(CONFIG_GROUP, "lastHerbHarvestMs",
			String.valueOf(repeatables.lastHerbHarvestMs));
	}

	/** On chosen-goal completion, auto-set the next pathway goal. */
	private void checkChosenCompletion()
	{
		if (chosenGoalId == null)
		{
			return;
		}
		Engine.Eval chosen = chosenEval();
		if (chosen != null && chosen.unlocked)
		{
			Engine.Eval next = Engine.frontier(evaluations);
			if (next != null && !next.upgrade.id.equals(chosenGoalId))
			{
				setChosenGoal(next.upgrade);
			}
		}
	}

	String panelSignature()
	{
		StringBuilder sb = new StringBuilder();
		sb.append(state.loggedIn).append('|').append(showUnlocked).append('|')
			.append(Engine.unlockedCount(evaluations)).append('|')
			.append(new TreeSet<>(state.overrides.keySet())).append('|')
			.append(guideUpgradeId).append('|').append(guideStepIndex)
			.append('|').append(travelLine()).append('|')
			.append(repeatables.statusLine(System.currentTimeMillis()))
			.append('|').append(deathTracker.lastPile() == null ? ""
				: deathTracker.lastPile().diedAtMs);
		Engine.Eval chosen = chosenEval();
		if (chosen != null)
		{
			sb.append('|').append(chosen.upgrade.id).append('|')
				.append(counter.progressLine(state, chosen)).append('|')
				.append(counter.etaLine(state, System.currentTimeMillis()));
		}
		return sb.toString();
	}

	// --- persistence (per RuneScape account profile) ---

	private void loadSavedState()
	{
		state.overrides.clear();
		String saved = configManager.getRSProfileConfiguration(CONFIG_GROUP, KEY_OVERRIDES);
		if (saved != null && !saved.isEmpty())
		{
			for (String part : saved.split(","))
			{
				String[] kv = part.split(":");
				if (kv.length == 2)
				{
					state.overrides.put(kv[0].trim(), Boolean.parseBoolean(kv[1].trim()));
				}
			}
		}
		seenItems.clear();
		String seen = configManager.getRSProfileConfiguration(CONFIG_GROUP, KEY_SEEN_ITEMS);
		if (seen != null && !seen.isEmpty())
		{
			for (String part : seen.split(","))
			{
				try
				{
					seenItems.add(Integer.parseInt(part.trim()));
				}
				catch (NumberFormatException ignored)
				{
					// skip corrupt entry
				}
			}
		}
		repeatables.lastBirdhouseMs = parseLong(
			configManager.getRSProfileConfiguration(CONFIG_GROUP, "lastBirdhouseMs"));
		repeatables.lastHerbHarvestMs = parseLong(
			configManager.getRSProfileConfiguration(CONFIG_GROUP, "lastHerbHarvestMs"));
		chosenGoalId = configManager.getRSProfileConfiguration(CONFIG_GROUP, KEY_CHOSEN);
		String show = configManager.getRSProfileConfiguration(CONFIG_GROUP, KEY_SHOW_UNLOCKED);
		showUnlocked = show == null ? config.showUnlocked() : Boolean.parseBoolean(show);
	}

	private void saveSeenItems()
	{
		StringBuilder sb = new StringBuilder();
		for (Integer id : new TreeSet<>(seenItems))
		{
			if (sb.length() > 0)
			{
				sb.append(',');
			}
			sb.append(id);
		}
		configManager.setRSProfileConfiguration(CONFIG_GROUP, KEY_SEEN_ITEMS, sb.toString());
	}

	private static long parseLong(String value)
	{
		if (value == null)
		{
			return 0;
		}
		try
		{
			return Long.parseLong(value.trim());
		}
		catch (NumberFormatException e)
		{
			return 0;
		}
	}

	private void saveOverrides()
	{
		StringBuilder sb = new StringBuilder();
		for (String id : new TreeSet<>(state.overrides.keySet()))
		{
			if (sb.length() > 0)
			{
				sb.append(',');
			}
			sb.append(id).append(':').append(state.overrides.get(id));
		}
		configManager.setRSProfileConfiguration(CONFIG_GROUP, KEY_OVERRIDES, sb.toString());
	}

	private String rateKey(Upgrade upgrade)
	{
		switch (upgrade.counter)
		{
			case XP:
				return KEY_RATE_PREFIX + upgrade.counterSkill.name();
			case GP:
				return KEY_RATE_PREFIX + "GP";
			default:
				return null;
		}
	}

	private double savedRate(Upgrade upgrade)
	{
		String key = rateKey(upgrade);
		if (key == null)
		{
			return 0;
		}
		String saved = configManager.getRSProfileConfiguration(CONFIG_GROUP, key);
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

	private void saveLearnedRate()
	{
		Upgrade goal = counter.goal();
		if (goal == null)
		{
			return;
		}
		String key = rateKey(goal);
		if (key == null)
		{
			return;
		}
		// Persist once the session sample is meaningful, so the next login
		// starts from the player's real rate instead of the typical one.
		if (counter.sessionGain() >= 5_000 && counter.currentRate() > 0)
		{
			configManager.setRSProfileConfiguration(CONFIG_GROUP, key,
				String.valueOf(Math.round(counter.currentRate())));
		}
	}

	private static BufferedImage icon()
	{
		BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = image.createGraphics();
		g.setColor(new Color(0x1B, 0x1B, 0x1B));
		g.fillRect(0, 0, 16, 16);
		g.setColor(new Color(0x7A, 0xC7, 0x4F));
		g.drawLine(3, 13, 6, 9);
		g.setColor(new Color(0x55, 0x55, 0x55));
		g.drawLine(6, 9, 10, 11);
		g.drawLine(10, 11, 13, 4);
		g.setColor(new Color(0x7A, 0xC7, 0x4F));
		g.fillOval(1, 11, 4, 4);
		g.setColor(new Color(0xC9, 0xA2, 0x27));
		g.fillOval(11, 2, 4, 4);
		g.dispose();
		return image;
	}
}
