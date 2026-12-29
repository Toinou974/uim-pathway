package com.uimbank;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.gameval.ItemID;
import net.runelite.client.game.ItemManager;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

/**
 * Draws the chest button and the bank-style window. Rendering only;
 * all state and input handling live in {@link UimBankPlugin}.
 */
public class UimBankOverlay extends Overlay
{
	static final int WINDOW_W = 436;
	static final int HEADER_H = 34;
	static final int TABS_H = 56;
	static final int FOOTER_H = 46;
	static final int COLS = 8;
	static final int CELL_W = 48;
	static final int CELL_H = 40;
	static final int VISIBLE_ROWS = 9;
	static final int WINDOW_H = HEADER_H + TABS_H + VISIBLE_ROWS * CELL_H + FOOTER_H;
	static final int BUTTON_SIZE = 44;

	private static final Color BG = new Color(33, 29, 24);
	private static final Color PANEL = new Color(58, 51, 42);
	private static final Color PANEL_DARK = new Color(44, 39, 33);
	private static final Color BORDER = new Color(87, 74, 56);
	private static final Color BORDER_LIGHT = new Color(122, 106, 82);
	private static final Color TITLE_ORANGE = new Color(255, 152, 31);
	private static final Color TEXT = new Color(232, 220, 192);
	private static final Color TEXT_DIM = new Color(184, 168, 136);
	private static final Color QTY_YELLOW = new Color(255, 255, 0);
	private static final Color QTY_WHITE = new Color(255, 255, 255);
	private static final Color QTY_GREEN = new Color(0, 255, 128);
	private static final Color TAB_SELECTED = new Color(255, 152, 31);

	private final Client client;
	private final ItemManager itemManager;
	// Set by the plugin in startUp. Injecting the plugin here would be a
	// circular dependency (the plugin injects this overlay), which makes
	// Guice fail to construct the plugin at all.
	private UimBankPlugin plugin;

	// Hit regions from the last render, used by the plugin's mouse listener.
	Rectangle buttonRect;
	Rectangle windowRect;
	Rectangle closeRect;
	Rectangle searchRect;
	Rectangle titleRect;
	final List<Rectangle> tabRects = new ArrayList<>();
	final List<StorageType> tabRectTypes = new ArrayList<>(); // null entry = All tab
	final List<Rectangle> itemRects = new ArrayList<>();
	final List<StoredItem> itemRectItems = new ArrayList<>();

	@Inject
	UimBankOverlay(Client client, ItemManager itemManager)
	{
		this.client = client;
		this.itemManager = itemManager;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_WIDGETS);
		setPriority(PRIORITY_HIGH);
	}

	void setPlugin(UimBankPlugin plugin)
	{
		this.plugin = plugin;
	}

	@Override
	public Dimension render(Graphics2D g)
	{
		if (plugin == null)
		{
			return null;
		}
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		if (plugin.isShowButton())
		{
			renderButton(g);
		}
		if (plugin.isWindowOpen())
		{
			renderWindow(g);
		}
		return null;
	}

	private void renderButton(Graphics2D g)
	{
		int x = plugin.getButtonX();
		int y = plugin.getButtonY();
		buttonRect = new Rectangle(x, y, BUTTON_SIZE, BUTTON_SIZE);
		g.setColor(new Color(58, 51, 42, 220));
		g.fillRoundRect(x, y, BUTTON_SIZE, BUTTON_SIZE, 8, 8);
		g.setColor(BORDER_LIGHT);
		g.setStroke(new BasicStroke(1.5f));
		g.drawRoundRect(x, y, BUTTON_SIZE, BUTTON_SIZE, 8, 8);
		BufferedImage chest = itemManager.getImage(ItemID.CASKET);
		if (chest != null)
		{
			g.drawImage(chest, x + 4, y + 6, 36, 32, null);
		}
	}

	private void renderWindow(Graphics2D g)
	{
		int wx = plugin.getWindowX(client.getCanvasWidth(), WINDOW_W);
		int wy = plugin.getWindowY(client.getCanvasHeight(), WINDOW_H);
		windowRect = new Rectangle(wx, wy, WINDOW_W, WINDOW_H);
		titleRect = new Rectangle(wx, wy, WINDOW_W, HEADER_H);
		tabRects.clear();
		tabRectTypes.clear();
		itemRects.clear();
		itemRectItems.clear();

		// Frame
		g.setColor(BG);
		g.fillRect(wx, wy, WINDOW_W, WINDOW_H);
		g.setColor(BORDER);
		g.setStroke(new BasicStroke(3f));
		g.drawRect(wx + 1, wy + 1, WINDOW_W - 3, WINDOW_H - 3);
		g.setColor(BORDER_LIGHT);
		g.setStroke(new BasicStroke(1f));
		g.drawRect(wx + 4, wy + 4, WINDOW_W - 9, WINDOW_H - 9);

		renderHeader(g, wx, wy);
		if (plugin.getDeathSecondsLeft() > 0)
		{
			int secs = plugin.getDeathSecondsLeft();
			String banner = "Death pile: " + (secs / 60) + ":"
				+ String.format("%02d", secs % 60) + " left";
			g.setFont(FontManager.getRunescapeBoldFont());
			FontMetrics bfm = g.getFontMetrics();
			int bw = bfm.stringWidth(banner) + 16;
			int bx = wx + (WINDOW_W - bw) / 2;
			g.setColor(new Color(120, 20, 20, 235));
			g.fillRect(bx, wy + HEADER_H - 2, bw, 20);
			g.setColor(Color.WHITE);
			g.drawString(banner, bx + 8, wy + HEADER_H + 13);
		}
		renderTabs(g, wx, wy + HEADER_H);
		renderGrid(g, wx, wy + HEADER_H + TABS_H);
		renderFooter(g, wx, wy + WINDOW_H - FOOTER_H);
		StoredItem dragged = plugin.getDragItem();
		if (dragged != null)
		{
			BufferedImage sprite = itemManager.getImage(dragged.getItemId(), dragged.getQuantity(), false);
			if (sprite != null)
			{
				g.drawImage(sprite, plugin.getMouseX() - 18, plugin.getMouseY() - 16, 36, 32, null);
			}
		}
		else
		{
			renderTooltip(g);
		}
	}

	private void renderHeader(Graphics2D g, int wx, int wy)
	{
		BankModel model = plugin.getModel();
		g.setFont(FontManager.getRunescapeSmallFont());
		g.setColor(QTY_YELLOW);
		g.drawString(Integer.toString(model.distinctCount()), wx + 12, wy + 15);

		String title = "The Bank of " + plugin.getPlayerName()
			+ " (" + BankModel.formatValue(plugin.getTotalValue()) + ")";
		g.setFont(FontManager.getRunescapeBoldFont());
		FontMetrics fm = g.getFontMetrics();
		int tx = wx + (WINDOW_W - fm.stringWidth(title)) / 2;
		g.setColor(Color.BLACK);
		g.drawString(title, tx + 1, wy + 23);
		g.setColor(TITLE_ORANGE);
		g.drawString(title, tx, wy + 22);

		int cx = wx + WINDOW_W - 32;
		int cy = wy + 6;
		closeRect = new Rectangle(cx, cy, 22, 22);
		g.setColor(PANEL);
		g.fillRect(cx, cy, 22, 22);
		g.setColor(BORDER_LIGHT);
		g.drawRect(cx, cy, 22, 22);
		g.setColor(TEXT);
		g.setFont(FontManager.getRunescapeBoldFont());
		g.drawString("×", cx + 7, cy + 16);
	}

	private void renderTabs(Graphics2D g, int wx, int ty)
	{
		List<StorageType> tabs = plugin.getModel().tabs();
		int count = tabs.size() + 1;
		int tabW = Math.min(42, (WINDOW_W - 24) / count - 4);
		int tabH = 48;
		int x = wx + 12;
		int y = ty + 5;

		// All tab
		drawTab(g, x, y, tabW, tabH, null, plugin.getSelectedTab() == null);
		x += tabW + 4;
		for (StorageType type : tabs)
		{
			drawTab(g, x, y, tabW, tabH, type, plugin.getSelectedTab() == type);
			x += tabW + 4;
		}
	}

	private void drawTab(Graphics2D g, int x, int y, int w, int h, StorageType type, boolean selected)
	{
		tabRects.add(new Rectangle(x, y, w, h));
		tabRectTypes.add(type);
		g.setColor(selected ? PANEL : PANEL_DARK);
		g.fillRect(x, y, w, h);
		g.setColor(selected ? TAB_SELECTED : BORDER);
		g.setStroke(new BasicStroke(selected ? 2f : 1f));
		g.drawRect(x, y, w, h);
		if (type == null)
		{
			g.setFont(FontManager.getRunescapeBoldFont());
			g.setColor(TEXT);
			FontMetrics fm = g.getFontMetrics();
			String inf = "All";
			g.drawString(inf, x + (w - fm.stringWidth(inf)) / 2, y + 22);
		}
		else
		{
			StoredItem first = plugin.getFirstItem(type);
			BufferedImage icon = itemManager.getImage(
				first != null ? first.getItemId() : type.getIconItemId());
			if (icon != null)
			{
				int iw = Math.min(32, w - 6);
				g.drawImage(icon, x + (w - iw) / 2, y + 2, iw, 28, null);
			}
		}
		// Short label under the icon
		String label = type == null ? "All" : shortLabel(type);
		g.setFont(FontManager.getRunescapeSmallFont());
		FontMetrics lfm = g.getFontMetrics();
		while (label.length() > 3 && lfm.stringWidth(label) > w - 2)
		{
			label = label.substring(0, label.length() - 1);
		}
		g.setColor(selected ? TEXT : TEXT_DIM);
		g.drawString(label, x + (w - lfm.stringWidth(label)) / 2, y + h - 5);
	}

	private void renderGrid(Graphics2D g, int wx, int gy)
	{
		List<StoredItem> items = plugin.getVisibleItems();
		int gridX = wx + 12;
		int rows = (items.size() + COLS - 1) / COLS;
		int maxScroll = Math.max(0, rows - VISIBLE_ROWS);
		int scroll = Math.min(plugin.getScrollRows(), maxScroll);

		g.setFont(FontManager.getRunescapeSmallFont());
		for (int i = scroll * COLS; i < items.size() && i < (scroll + VISIBLE_ROWS) * COLS; i++)
		{
			StoredItem item = items.get(i);
			int col = i % COLS;
			int row = i / COLS - scroll;
			int x = gridX + col * CELL_W;
			int y = gy + row * CELL_H;
			itemRects.add(new Rectangle(x, y, CELL_W, CELL_H));
			itemRectItems.add(item);

			BufferedImage sprite = itemManager.getImage(item.getItemId(), item.getQuantity(), false);
			if (sprite != null)
			{
				g.drawImage(sprite, x + 6, y + 4, 36, 32, null);
			}
			if (item.getQuantity() > 1)
			{
				g.setColor(quantityColor(item.getQuantity()));
				String qty = BankModel.formatQuantity(item.getQuantity());
				g.setColor(Color.BLACK);
				g.drawString(qty, x + 3, y + 11);
				g.setColor(quantityColor(item.getQuantity()));
				g.drawString(qty, x + 2, y + 10);
			}
		}

		if (items.isEmpty())
		{
			g.setFont(FontManager.getRunescapeFont());
			g.setColor(TEXT_DIM);
			String empty = plugin.getSearchText().isEmpty()
				? "Nothing here yet. Open your storages in game and they will appear."
				: "No items match your search.";
			g.drawString(empty, gridX + 4, gy + 24);
		}

		// Scrollbar
		if (rows > VISIBLE_ROWS)
		{
			int barX = wx + WINDOW_W - 24;
			int barH = VISIBLE_ROWS * CELL_H;
			g.setColor(PANEL_DARK);
			g.fillRect(barX, gy, 12, barH);
			g.setColor(BORDER);
			g.drawRect(barX, gy, 12, barH);
			int thumbH = Math.max(24, barH * VISIBLE_ROWS / rows);
			int thumbY = gy + (maxScroll == 0 ? 0 : (barH - thumbH) * scroll / maxScroll);
			g.setColor(PANEL);
			g.fillRect(barX + 1, thumbY, 10, thumbH);
			g.setColor(BORDER_LIGHT);
			g.drawRect(barX + 1, thumbY, 10, thumbH);
		}
	}

	private void renderFooter(Graphics2D g, int wx, int fy)
	{
		g.setColor(BORDER);
		g.drawLine(wx + 8, fy, wx + WINDOW_W - 8, fy);

		// Magnifier button
		int mx = wx + 12;
		int my = fy + 8;
		g.setColor(PANEL);
		g.fillRect(mx, my, 34, 30);
		g.setColor(BORDER_LIGHT);
		g.drawRect(mx, my, 34, 30);
		g.setColor(TEXT);
		g.setStroke(new BasicStroke(2f));
		g.drawOval(mx + 9, my + 6, 12, 12);
		g.drawLine(mx + 19, my + 16, mx + 26, my + 24);
		g.setStroke(new BasicStroke(1f));

		// Search box
		int sx = mx + 42;
		int sw = WINDOW_W - (sx - wx) - 12;
		searchRect = new Rectangle(sx, my, sw, 30);
		g.setColor(new Color(23, 20, 16));
		g.fillRect(sx, my, sw, 30);
		g.setColor(plugin.isSearchFocused() ? TAB_SELECTED : BORDER);
		g.drawRect(sx, my, sw, 30);
		g.setFont(FontManager.getRunescapeFont());
		String text = plugin.getSearchText();
		if (text.isEmpty() && !plugin.isSearchFocused())
		{
			g.setColor(TEXT_DIM);
			g.drawString("Search...", sx + 8, my + 20);
		}
		else
		{
			g.setColor(TEXT);
			String shown = text + (plugin.isSearchFocused() && (System.currentTimeMillis() / 500) % 2 == 0 ? "|" : "");
			g.drawString(shown, sx + 8, my + 20);
		}
	}

	private void renderTooltip(Graphics2D g)
	{
		if (plugin.isHoveredAllTab() || plugin.getHoveredTab() != null)
		{
			StorageType tab = plugin.getHoveredTab();
			String name = tab == null ? "Everything you own" : tab.getDisplayName();
			int count = tab == null
				? plugin.getModel().distinctCount()
				: plugin.getModel().getStorage(tab).size();
			long value = 0;
			java.util.List<StoredItem> tabItems = tab == null
				? plugin.getModel().allItems()
				: plugin.getModel().getStorage(tab);
			for (StoredItem item : tabItems)
			{
				value += plugin.getItemPrice(item.getItemId()) * item.getQuantity();
			}
			java.util.List<String> lines = new java.util.ArrayList<>();
			lines.add(name);
			lines.add(count + " items (" + BankModel.formatValue(value) + ")");
			if (tab == StorageType.DEATH_STORAGE && plugin.getDeathSecondsLeft() > 0)
			{
				int secs = plugin.getDeathSecondsLeft();
				lines.add("Pile despawns in " + (secs / 60) + ":"
					+ String.format("%02d", secs % 60));
			}
			drawTooltipLines(g, lines);
			return;
		}
		StoredItem hovered = plugin.getHoveredItem();
		if (hovered == null || windowRect == null)
		{
			return;
		}
		String name = plugin.getItemName(hovered.getItemId());
		List<String> lines = new ArrayList<>();
		lines.add(name + " × " + String.format("%,d", hovered.getQuantity()));
		for (Map.Entry<StorageType, Integer> entry : plugin.getModel().locationsOf(hovered.getItemId()).entrySet())
		{
			lines.add(entry.getKey().getDisplayName() + ": " + String.format("%,d", entry.getValue()));
		}

		drawTooltipLines(g, lines);
	}

	private void drawTooltipLines(Graphics2D g, List<String> lines)
	{
		g.setFont(FontManager.getRunescapeSmallFont());
		FontMetrics fm = g.getFontMetrics();
		int w = 0;
		for (String line : lines)
		{
			w = Math.max(w, fm.stringWidth(line));
		}
		w += 16;
		int h = lines.size() * 15 + 10;
		int x = Math.max(4, Math.min(plugin.getMouseX() + 14, client.getCanvasWidth() - w - 4));
		int y = Math.max(4, Math.min(plugin.getMouseY() + 18, client.getCanvasHeight() - h - 4));
		g.setColor(new Color(33, 29, 24, 235));
		g.fillRect(x, y, w, h);
		g.setColor(BORDER_LIGHT);
		g.drawRect(x, y, w, h);
		for (int i = 0; i < lines.size(); i++)
		{
			g.setColor(i == 0 ? TITLE_ORANGE : TEXT);
			g.drawString(lines.get(i), x + 8, y + 18 + i * 15);
		}
	}

	private static String shortLabel(StorageType type)
	{
		switch (type)
		{
			case INVENTORY:
				return "Inv";
			case EQUIPMENT:
				return "Worn";
			case LOOTING_BAG:
				return "Loot";
			case RUNE_POUCH:
				return "Runes";
			case COSTUME_ROOM:
				return "POH";
			case ARMOUR_CASE:
				return "Armour";
			case MAGIC_WARDROBE:
				return "Magic";
			case FANCY_DRESS_BOX:
				return "Fancy";
			case CAPE_RACK:
				return "Capes";
			case TOY_BOX:
				return "Toys";
			case TREASURE_CHEST:
				return "Clues";
			case BOOKCASE:
				return "Books";
			case STASH:
				return "STASH";
			case TOOL_LEPRECHAUN:
				return "Tools";
			case SEED_BOX:
				return "Seeds";
			case TACKLE_BOX:
				return "Tackle";
			case DEATH_STORAGE:
				return "Death";
			default:
				return type.getDisplayName();
		}
	}

	private static Color quantityColor(int quantity)
	{
		if (quantity >= 10_000_000)
		{
			return QTY_GREEN;
		}
		if (quantity >= 100_000)
		{
			return QTY_WHITE;
		}
		return QTY_YELLOW;
	}
}
