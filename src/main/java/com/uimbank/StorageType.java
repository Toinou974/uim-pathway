package com.uimbank;

import net.runelite.api.gameval.ItemID;

/**
 * A place a UIM can keep items. Tabs in the bank window are created for
 * every storage that currently holds something.
 */
public enum StorageType
{
	INVENTORY("Inventory", ItemID.COINS),
	EQUIPMENT("Equipment", ItemID.ABYSSAL_WHIP),
	LOOTING_BAG("Looting bag", ItemID.LOOTING_BAG),
	RUNE_POUCH("Rune pouch", ItemID.BH_RUNE_POUCH),
	COSTUME_ROOM("Costume room", ItemID.RUNE_PLATEBODY),
	ARMOUR_CASE("Armour case", ItemID.RUNE_PLATEBODY),
	MAGIC_WARDROBE("Magic wardrobe", ItemID.WIZARDS_ROBE),
	FANCY_DRESS_BOX("Fancy dress box", ItemID.HALLOWEENMASK_GREEN),
	CAPE_RACK("Cape rack", ItemID.GRACEFUL_CAPE),
	TOY_BOX("Toy box", ItemID.XMAS_YOYO),
	TREASURE_CHEST("Treasure chest", ItemID.CASKET),
	BOOKCASE("Bookcase", ItemID.MAGICTRAINING_BOOKOFMAGIC),
	STASH("STASH units", ItemID.TRAIL_ELITE_EMOTE_EXP1),
	TOOL_LEPRECHAUN("Tool leprechaun", ItemID.GARDENING_TROWEL),
	SEED_BOX("Seed box", ItemID.SEED_BOX),
	TACKLE_BOX("Tackle box", ItemID.FISHING_ROD),
	DEATH_STORAGE("Death storage", ItemID.SKULL);

	private final String displayName;
	private final int iconItemId;

	StorageType(String displayName, int iconItemId)
	{
		this.displayName = displayName;
		this.iconItemId = iconItemId;
	}

	public String getDisplayName()
	{
		return displayName;
	}

	/** Representative item sprite used as the tab icon. */
	public int getIconItemId()
	{
		return iconItemId;
	}
}
