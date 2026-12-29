package com.uimbank;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class BankModelTest
{
	private BankModel sample()
	{
		BankModel model = new BankModel();
		model.setStorage(StorageType.INVENTORY, Arrays.asList(
			new StoredItem(995, 78828), new StoredItem(561, 121)));
		model.setStorage(StorageType.LOOTING_BAG, Arrays.asList(
			new StoredItem(561, 471), new StoredItem(4151, 1)));
		model.setStorage(StorageType.ARMOUR_CASE, Collections.singletonList(new StoredItem(1127, 1)));
		return model;
	}

	@Test
	public void tabsOnlyForNonEmptyStorages()
	{
		BankModel model = sample();
		assertEquals(Arrays.asList(StorageType.INVENTORY, StorageType.LOOTING_BAG, StorageType.ARMOUR_CASE), model.tabs());
		model.setStorage(StorageType.ARMOUR_CASE, Collections.emptyList());
		assertFalse(model.hasStorage(StorageType.ARMOUR_CASE));
		assertEquals(2, model.tabs().size());
	}

	@Test
	public void allItemsMergesAcrossStorages()
	{
		List<StoredItem> all = sample().allItems();
		assertEquals(4, all.size());
		assertTrue(all.contains(new StoredItem(561, 592)));
		assertTrue(all.contains(new StoredItem(995, 78828)));
	}

	@Test
	public void locationsOfReportsEachStorage()
	{
		Map<StorageType, Integer> locations = sample().locationsOf(561);
		assertEquals(2, locations.size());
		assertEquals(Integer.valueOf(121), locations.get(StorageType.INVENTORY));
		assertEquals(Integer.valueOf(471), locations.get(StorageType.LOOTING_BAG));
	}

	@Test
	public void distinctCountAndValue()
	{
		BankModel model = sample();
		assertEquals(4, model.distinctCount());
		long value = model.totalValue(id -> id == 995 ? 1 : 1000);
		assertEquals(78828 + 592_000 + 1000 + 1000, value);
	}

	@Test
	public void searchFiltersByName()
	{
		List<StoredItem> items = sample().allItems();
		List<StoredItem> matches = BankModel.search(items, "nature",
			id -> id == 561 ? "Nature rune" : "Coins");
		assertEquals(1, matches.size());
		assertEquals(561, matches.get(0).getItemId());
		assertEquals(items.size(), BankModel.search(items, "  ", id -> "x").size());
		assertTrue(BankModel.search(items, "dragon", id -> "Coins").isEmpty());
	}

	@Test
	public void formatValueLikeBank()
	{
		assertEquals("0", BankModel.formatValue(0));
		assertEquals("99,999", BankModel.formatValue(99_999));
		assertEquals("264K", BankModel.formatValue(264_000));
		assertEquals("112M", BankModel.formatValue(112_000_000));
		assertEquals("1.2B", BankModel.formatValue(1_234_567_890L));
	}

	@Test
	public void formatQuantityLikeBank()
	{
		assertEquals("52", BankModel.formatQuantity(52));
		assertEquals("78828", BankModel.formatQuantity(78828));
		assertEquals("100K", BankModel.formatQuantity(100_000));
		assertEquals("10M", BankModel.formatQuantity(10_000_000));
	}

	@Test
	public void encodeDecodeRoundTrip()
	{
		List<StoredItem> items = Arrays.asList(new StoredItem(995, 78828), new StoredItem(561, 471));
		assertEquals(items, BankModel.decode(BankModel.encode(items)));
		assertTrue(BankModel.decode(null).isEmpty());
		assertTrue(BankModel.decode("").isEmpty());
		assertEquals(1, BankModel.decode("garbage,561:10,0:5,7:0").size());
	}
}
