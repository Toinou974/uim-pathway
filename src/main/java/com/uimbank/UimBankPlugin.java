package com.uimbank;

import com.google.inject.Provides;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.Player;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.ItemContainerChanged;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.game.ItemManager;
import net.runelite.client.input.KeyListener;
import net.runelite.client.input.KeyManager;
import net.runelite.client.input.MouseListener;
import net.runelite.client.input.MouseManager;
import net.runelite.client.input.MouseWheelListener;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;

/**
 * UIM Bank: a bank-style window showing everything an Ultimate Ironman
 * owns, tabbed by where it is stored. Viewing and search only.
 *
 * Inventory and equipment are live. Other storages (looting bag, costume
 * room, STASH units, ...) can only be read while their interface is open,
 * so their contents are latched on every open and persisted per profile.
 */
@Slf4j
@PluginDescriptor(
	name = "UIM Bank",
	description = "A bank window for Ultimate Ironmen: everything you own, tabbed by storage",
	tags = {"uim", "ultimate ironman", "bank", "storage"}
)
public class UimBankPlugin extends Plugin implements MouseListener, MouseWheelListener, KeyListener
{
	/**
	 * Item containers the game sends when a storage is opened, mapped to
	 * their storage. This is the reliable detection path: opening the
	 * looting bag / costume room furniture / etc. fires
	 * ItemContainerChanged with these ids. Several containers can feed
	 * one storage (treasure chest clue tiers, cape rack pages); their
	 * contents are merged.
	 */
	private static final Map<Integer, StorageType> CONTAINER_STORAGES = new HashMap<>();
	/**
	 * Storages with no item container, latched by scanning their
	 * interface widgets while open, mapped by interface group id.
	 */
	private static final Map<Integer, StorageType> LATCHED_INTERFACES = new HashMap<>();

	static
	{
		CONTAINER_STORAGES.put(InventoryID.LOOTING_BAG, StorageType.LOOTING_BAG);
		CONTAINER_STORAGES.put(InventoryID.SEED_BOX, StorageType.SEED_BOX);
		CONTAINER_STORAGES.put(InventoryID.TACKLE_BOX, StorageType.TACKLE_BOX);
		CONTAINER_STORAGES.put(InventoryID.GRAVESTONE, StorageType.DEATH_STORAGE);
		CONTAINER_STORAGES.put(InventoryID.POH_COSTUME_ROOM_ARMOUR_INV, StorageType.ARMOUR_CASE);
		CONTAINER_STORAGES.put(InventoryID.POH_COSTUME_ROOM_MAGIC_WARDROBE_INV, StorageType.MAGIC_WARDROBE);
		CONTAINER_STORAGES.put(InventoryID.POH_COSTUME_ROOM_AME_INV, StorageType.FANCY_DRESS_BOX);
		CONTAINER_STORAGES.put(InventoryID.POH_COSTUME_ROOM_HOLIDAY_ITEMS_INV, StorageType.TOY_BOX);
		CONTAINER_STORAGES.put(InventoryID.POH_COSTUME_ROOM_CAPES_INV, StorageType.CAPE_RACK);
		CONTAINER_STORAGES.put(InventoryID.POH_COSTUME_ROOM_CAPES_INV_PAGE2, StorageType.CAPE_RACK);
		CONTAINER_STORAGES.put(InventoryID.POH_COSTUME_ROOM_TREASURE_TRAIL_0_INV, StorageType.TREASURE_CHEST);
		CONTAINER_STORAGES.put(InventoryID.POH_COSTUME_ROOM_TREASURE_TRAIL_1_INV, StorageType.TREASURE_CHEST);
		CONTAINER_STORAGES.put(InventoryID.POH_COSTUME_ROOM_TREASURE_TRAIL_2_INV, StorageType.TREASURE_CHEST);
		CONTAINER_STORAGES.put(InventoryID.POH_COSTUME_ROOM_TREASURE_TRAIL_3_INV, StorageType.TREASURE_CHEST);
		CONTAINER_STORAGES.put(InventoryID.POH_COSTUME_ROOM_TREASURE_TRAIL_1A_INV, StorageType.TREASURE_CHEST);
		CONTAINER_STORAGES.put(InventoryID.POH_COSTUME_ROOM_TREASURE_TRAIL_2A_INV, StorageType.TREASURE_CHEST);
		CONTAINER_STORAGES.put(InventoryID.POH_COSTUME_ROOM_TREASURE_TRAIL_3A_INV, StorageType.TREASURE_CHEST);

		LATCHED_INTERFACES.put(InterfaceID.RUNE_POUCH, StorageType.RUNE_POUCH);
		LATCHED_INTERFACES.put(InterfaceID.HIDEY_HOLES, StorageType.STASH);
		LATCHED_INTERFACES.put(InterfaceID.FARMING_TOOLS, StorageType.TOOL_LEPRECHAUN);
		LATCHED_INTERFACES.put(InterfaceID.POH_BOOKCASE, StorageType.BOOKCASE);
	}

	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Inject
	private UimBankConfig config;

	@Inject
	private ConfigManager configManager;

	@Inject
	private ItemManager itemManager;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private MouseManager mouseManager;

	@Inject
	private KeyManager keyManager;

	@Inject
	private UimBankOverlay overlay;

	private final BankModel model = new BankModel();
	/** Last contents seen per item container, for merging into storages. */
	private final Map<Integer, List<StoredItem>> containerItems = new HashMap<>();
	private final Map<Integer, String> nameCache = new HashMap<>();

	private boolean windowOpen;
	private StorageType selectedTab; // null = All
	private String searchText = "";
	private boolean searchFocused;
	private int scrollRows;
	private int buttonX;
	private int buttonY;
	private int windowX = -1;
	private int windowY = -1;
	private int mouseX;
	private int mouseY;
	private StoredItem hoveredItem;

	// Drag state
	private boolean draggingButton;
	private boolean draggingWindow;
	private int dragOffsetX;
	private int dragOffsetY;
	private int pressX;
	private int pressY;
	private boolean pressOnButton;

	@Provides
	UimBankConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(UimBankConfig.class);
	}

	@Override
	protected void startUp()
	{
		buttonX = config.buttonX();
		buttonY = config.buttonY();
		overlay.setPlugin(this);
		overlayManager.add(overlay);
		mouseManager.registerMouseListener(this);
		mouseManager.registerMouseWheelListener(this);
		keyManager.registerKeyListener(this);
		loadLatched();
		// No refreshLiveContainers() here: startUp runs on the EDT and
		// client.getItemContainer must be called on the client thread.
		// Inventory/equipment populate via onGameStateChanged and
		// ItemContainerChanged, which run on the client thread.
		clientThread.invoke(this::refreshLiveContainers);
		log.debug("UIM Bank started");
	}

	@Override
	protected void shutDown()
	{
		overlayManager.remove(overlay);
		mouseManager.unregisterMouseListener(this);
		mouseManager.unregisterMouseWheelListener(this);
		keyManager.unregisterKeyListener(this);
		windowOpen = false;
		searchFocused = false;
	}

	// ------------------------------------------------------------------
	// Detection
	// ------------------------------------------------------------------

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		if (event.getGameState() == GameState.LOGGED_IN)
		{
			loadLatched();
			refreshLiveContainers();
		}
	}

	@Subscribe
	public void onItemContainerChanged(ItemContainerChanged event)
	{
		if (event.getContainerId() == InventoryID.INV)
		{
			model.setStorage(StorageType.INVENTORY, toStoredItems(event.getItemContainer()));
		}
		else if (event.getContainerId() == InventoryID.WORN)
		{
			model.setStorage(StorageType.EQUIPMENT, toStoredItems(event.getItemContainer()));
		}
		else
		{
			StorageType type = CONTAINER_STORAGES.get(event.getContainerId());
			if (type != null)
			{
				containerItems.put(event.getContainerId(), toStoredItems(event.getItemContainer()));
				latch(type, mergedContainerItems(type));
			}
		}
	}

	/** Merge every container feeding a storage into one item list. */
	private List<StoredItem> mergedContainerItems(StorageType type)
	{
		Map<Integer, Integer> merged = new LinkedHashMap<>();
		for (Map.Entry<Integer, StorageType> entry : CONTAINER_STORAGES.entrySet())
		{
			if (entry.getValue() != type)
			{
				continue;
			}
			List<StoredItem> items = containerItems.get(entry.getKey());
			if (items == null)
			{
				continue;
			}
			for (StoredItem item : items)
			{
				merged.merge(item.getItemId(), item.getQuantity(), Integer::sum);
			}
		}
		List<StoredItem> result = new ArrayList<>();
		for (Map.Entry<Integer, Integer> entry : merged.entrySet())
		{
			result.add(new StoredItem(entry.getKey(), entry.getValue()));
		}
		return result;
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		// Latch storages that have no item container by scanning their
		// interface while it is open. Sub-interfaces are not widget
		// roots, so each known group is fetched directly.
		for (Map.Entry<Integer, StorageType> entry : LATCHED_INTERFACES.entrySet())
		{
			Widget root = client.getWidget(entry.getKey(), 0);
			if (root == null || root.isHidden())
			{
				continue;
			}
			StorageType type = entry.getValue();
			List<StoredItem> items = scanItems(root, type == StorageType.STASH);
			if (!items.isEmpty())
			{
				latch(type, items);
			}
		}
	}

	private void refreshLiveContainers()
	{
		ItemContainer inventory = client.getItemContainer(InventoryID.INV);
		if (inventory != null)
		{
			model.setStorage(StorageType.INVENTORY, toStoredItems(inventory));
		}
		ItemContainer equipment = client.getItemContainer(InventoryID.WORN);
		if (equipment != null)
		{
			model.setStorage(StorageType.EQUIPMENT, toStoredItems(equipment));
		}
		for (Map.Entry<Integer, StorageType> entry : CONTAINER_STORAGES.entrySet())
		{
			ItemContainer container = client.getItemContainer(entry.getKey());
			if (container != null)
			{
				List<StoredItem> items = toStoredItems(container);
				if (!items.isEmpty())
				{
					containerItems.put(entry.getKey(), items);
					latch(entry.getValue(), mergedContainerItems(entry.getValue()));
				}
			}
		}
	}

	private static List<StoredItem> toStoredItems(ItemContainer container)
	{
		List<StoredItem> items = new ArrayList<>();
		for (Item item : container.getItems())
		{
			if (item != null && item.getId() > 0 && item.getQuantity() > 0)
			{
				items.add(new StoredItem(item.getId(), item.getQuantity()));
			}
		}
		return items;
	}

	private void latch(StorageType type, List<StoredItem> items)
	{
		List<StoredItem> previous = model.getStorage(type);
		if (previous.equals(items))
		{
			return;
		}
		model.setStorage(type, items);
		configManager.setRSProfileConfiguration(UimBankConfig.GROUP, "storage." + type.name(), BankModel.encode(items));
		log.debug("Latched {} items for {}", items.size(), type);
	}

	private void loadLatched()
	{
		for (StorageType type : StorageType.values())
		{
			if (type == StorageType.INVENTORY || type == StorageType.EQUIPMENT)
			{
				continue;
			}
			String encoded = configManager.getRSProfileConfiguration(UimBankConfig.GROUP, "storage." + type.name());
			if (encoded != null)
			{
				model.setStorage(type, BankModel.decode(encoded));
			}
		}
	}

	/**
	 * Collects item stacks shown in an interface. When {@code maxPerItem}
	 * is set (costume room, STASH) repeated widgets for the same item keep
	 * the largest quantity instead of summing, since those interfaces can
	 * draw an item more than once.
	 */
	private List<StoredItem> scanItems(Widget root, boolean maxPerItem)
	{
		Map<Integer, Integer> found = new LinkedHashMap<>();
		scanWidget(root, found, maxPerItem, 0);
		List<StoredItem> items = new ArrayList<>();
		for (Map.Entry<Integer, Integer> entry : found.entrySet())
		{
			items.add(new StoredItem(entry.getKey(), entry.getValue()));
		}
		return items;
	}

	private void scanWidget(Widget widget, Map<Integer, Integer> found, boolean maxPerItem, int depth)
	{
		if (widget == null || depth > 12 || widget.isHidden())
		{
			return;
		}
		int itemId = widget.getItemId();
		int quantity = widget.getItemQuantity();
		if (itemId > 0 && quantity > 0)
		{
			if (maxPerItem)
			{
				found.merge(itemId, quantity, Math::max);
			}
			else
			{
				found.merge(itemId, quantity, Integer::sum);
			}
		}
		scanChildren(widget.getDynamicChildren(), found, maxPerItem, depth);
		scanChildren(widget.getStaticChildren(), found, maxPerItem, depth);
		scanChildren(widget.getNestedChildren(), found, maxPerItem, depth);
	}

	private void scanChildren(Widget[] children, Map<Integer, Integer> found, boolean maxPerItem, int depth)
	{
		if (children == null)
		{
			return;
		}
		for (Widget child : children)
		{
			scanWidget(child, found, maxPerItem, depth + 1);
		}
	}

	// ------------------------------------------------------------------
	// State for the overlay
	// ------------------------------------------------------------------

	BankModel getModel()
	{
		return model;
	}

	boolean isWindowOpen()
	{
		return windowOpen;
	}

	boolean isShowButton()
	{
		return config.showChestButton();
	}

	int getButtonX()
	{
		return buttonX;
	}

	int getButtonY()
	{
		return buttonY;
	}

	int getWindowX(int canvasWidth, int windowWidth)
	{
		if (windowX < 0)
		{
			windowX = Math.max(0, (canvasWidth - windowWidth) / 2);
		}
		return Math.min(windowX, Math.max(0, canvasWidth - windowWidth));
	}

	int getWindowY(int canvasHeight, int windowHeight)
	{
		if (windowY < 0)
		{
			windowY = Math.max(0, (canvasHeight - windowHeight) / 2);
		}
		return Math.min(windowY, Math.max(0, canvasHeight - windowHeight));
	}

	StorageType getSelectedTab()
	{
		if (selectedTab != null && !model.hasStorage(selectedTab))
		{
			selectedTab = null;
		}
		return selectedTab;
	}

	String getSearchText()
	{
		return searchText;
	}

	boolean isSearchFocused()
	{
		return searchFocused;
	}

	int getScrollRows()
	{
		return scrollRows;
	}

	int getMouseX()
	{
		return mouseX;
	}

	int getMouseY()
	{
		return mouseY;
	}

	StoredItem getHoveredItem()
	{
		return hoveredItem;
	}

	String getPlayerName()
	{
		Player player = client.getLocalPlayer();
		if (player != null && player.getName() != null && !player.getName().isEmpty())
		{
			return player.getName();
		}
		return "You";
	}

	long getTotalValue()
	{
		return model.totalValue(id -> itemManager.getItemPrice(id));
	}

	String getItemName(int itemId)
	{
		return nameCache.computeIfAbsent(itemId, id ->
		{
			try
			{
				return itemManager.getItemComposition(id).getName();
			}
			catch (RuntimeException e)
			{
				return "Item " + id;
			}
		});
	}

	List<StoredItem> getVisibleItems()
	{
		StorageType tab = getSelectedTab();
		List<StoredItem> items = tab == null ? model.allItems() : model.getStorage(tab);
		return BankModel.search(items, searchText, this::getItemName);
	}

	// ------------------------------------------------------------------
	// Input: only the plugin's own button/window. Everything else passes
	// through untouched.
	// ------------------------------------------------------------------

	@Override
	public MouseEvent mousePressed(MouseEvent e)
	{
		mouseX = e.getX();
		mouseY = e.getY();
		pressX = e.getX();
		pressY = e.getY();
		pressOnButton = isShowButton() && overlay.buttonRect != null && overlay.buttonRect.contains(e.getPoint());
		if (pressOnButton)
		{
			draggingButton = true;
			dragOffsetX = e.getX() - buttonX;
			dragOffsetY = e.getY() - buttonY;
			e.consume();
			return e;
		}
		if (windowOpen && (overlay.windowRect == null || !overlay.windowRect.contains(e.getPoint())))
		{
			// Click outside the window closes it; the click itself
			// still goes through to the game.
			windowOpen = false;
			searchFocused = false;
			return e;
		}
		if (windowOpen && overlay.windowRect != null && overlay.windowRect.contains(e.getPoint()))
		{
			if (overlay.closeRect != null && overlay.closeRect.contains(e.getPoint()))
			{
				windowOpen = false;
				searchFocused = false;
			}
			else if (overlay.searchRect != null && overlay.searchRect.contains(e.getPoint()))
			{
				searchFocused = true;
			}
			else
			{
				searchFocused = false;
				boolean onTab = false;
				for (int i = 0; i < overlay.tabRects.size(); i++)
				{
					if (overlay.tabRects.get(i).contains(e.getPoint()))
					{
						selectedTab = overlay.tabRectTypes.get(i);
						scrollRows = 0;
						onTab = true;
						break;
					}
				}
				if (!onTab && overlay.titleRect != null && overlay.titleRect.contains(e.getPoint()))
				{
					draggingWindow = true;
					dragOffsetX = e.getX() - getWindowX(client.getCanvasWidth(), UimBankOverlay.WINDOW_W);
					dragOffsetY = e.getY() - getWindowY(client.getCanvasHeight(), UimBankOverlay.WINDOW_H);
				}
			}
			e.consume();
		}
		return e;
	}

	@Override
	public MouseEvent mouseReleased(MouseEvent e)
	{
		if (draggingButton)
		{
			draggingButton = false;
			boolean moved = Math.abs(e.getX() - pressX) > 4 || Math.abs(e.getY() - pressY) > 4;
			if (moved)
			{
				configManager.setConfiguration(UimBankConfig.GROUP, "buttonX", buttonX);
				configManager.setConfiguration(UimBankConfig.GROUP, "buttonY", buttonY);
			}
			else if (pressOnButton)
			{
				windowOpen = !windowOpen;
				if (!windowOpen)
				{
					searchFocused = false;
				}
			}
			e.consume();
		}
		draggingWindow = false;
		pressOnButton = false;
		return e;
	}

	@Override
	public MouseEvent mouseDragged(MouseEvent e)
	{
		mouseX = e.getX();
		mouseY = e.getY();
		if (draggingButton)
		{
			buttonX = clamp(e.getX() - dragOffsetX, 0, client.getCanvasWidth() - UimBankOverlay.BUTTON_SIZE);
			buttonY = clamp(e.getY() - dragOffsetY, 0, client.getCanvasHeight() - UimBankOverlay.BUTTON_SIZE);
			e.consume();
		}
		else if (draggingWindow)
		{
			windowX = clamp(e.getX() - dragOffsetX, 0, client.getCanvasWidth() - UimBankOverlay.WINDOW_W);
			windowY = clamp(e.getY() - dragOffsetY, 0, client.getCanvasHeight() - UimBankOverlay.WINDOW_H);
			e.consume();
		}
		return e;
	}

	@Override
	public MouseEvent mouseMoved(MouseEvent e)
	{
		mouseX = e.getX();
		mouseY = e.getY();
		hoveredItem = null;
		if (windowOpen)
		{
			for (int i = 0; i < overlay.itemRects.size(); i++)
			{
				Rectangle rect = overlay.itemRects.get(i);
				if (rect.contains(e.getPoint()))
				{
					hoveredItem = overlay.itemRectItems.get(i);
					break;
				}
			}
		}
		return e;
	}

	@Override
	public MouseWheelEvent mouseWheelMoved(MouseWheelEvent e)
	{
		if (windowOpen && (overlay.windowRect == null || !overlay.windowRect.contains(e.getPoint())))
		{
			// Click outside the window closes it; the click itself
			// still goes through to the game.
			windowOpen = false;
			searchFocused = false;
			return e;
		}
		if (windowOpen && overlay.windowRect != null && overlay.windowRect.contains(e.getPoint()))
		{
			int rows = (getVisibleItems().size() + UimBankOverlay.COLS - 1) / UimBankOverlay.COLS;
			int maxScroll = Math.max(0, rows - UimBankOverlay.VISIBLE_ROWS);
			scrollRows = clamp(scrollRows + e.getWheelRotation(), 0, maxScroll);
			e.consume();
		}
		return e;
	}

	@Override
	public void keyTyped(KeyEvent e)
	{
		if (!windowOpen || !searchFocused)
		{
			return;
		}
		char c = e.getKeyChar();
		if (c >= 32 && c < 127 && searchText.length() < 40)
		{
			searchText += c;
			scrollRows = 0;
		}
		e.consume();
	}

	@Override
	public void keyPressed(KeyEvent e)
	{
		if (windowOpen && e.getKeyCode() == KeyEvent.VK_ESCAPE)
		{
			windowOpen = false;
			searchFocused = false;
			e.consume();
			return;
		}
		if (!windowOpen || !searchFocused)
		{
			return;
		}
		switch (e.getKeyCode())
		{
			case KeyEvent.VK_BACK_SPACE:
				if (!searchText.isEmpty())
				{
					searchText = searchText.substring(0, searchText.length() - 1);
					scrollRows = 0;
				}
				e.consume();
				break;
			case KeyEvent.VK_ENTER:
				searchFocused = false;
				e.consume();
				break;
			default:
				break;
		}
	}

	@Override
	public void keyReleased(KeyEvent e)
	{
	}

	@Override
	public MouseEvent mouseClicked(MouseEvent e)
	{
		if (pressOnButton || (windowOpen && overlay.windowRect != null && overlay.windowRect.contains(e.getPoint())))
		{
			e.consume();
		}
		return e;
	}

	@Override
	public MouseEvent mouseEntered(MouseEvent e)
	{
		return e;
	}

	@Override
	public MouseEvent mouseExited(MouseEvent e)
	{
		hoveredItem = null;
		return e;
	}

	private static int clamp(int value, int min, int max)
	{
		return Math.max(min, Math.min(max, value));
	}
}
