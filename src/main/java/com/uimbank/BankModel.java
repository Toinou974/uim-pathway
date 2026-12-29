package com.uimbank;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.function.ToLongFunction;

/**
 * Pure aggregation/search/formatting logic for the UIM bank window.
 * No client dependencies so it can be unit tested headlessly.
 */
public final class BankModel
{
	private final EnumMap<StorageType, List<StoredItem>> storages = new EnumMap<>(StorageType.class);

	public void setStorage(StorageType type, List<StoredItem> items)
	{
		List<StoredItem> clean = new ArrayList<>();
		if (items != null)
		{
			for (StoredItem item : items)
			{
				if (item != null && item.getItemId() > 0 && item.getQuantity() > 0)
				{
					clean.add(item);
				}
			}
		}
		if (clean.isEmpty())
		{
			storages.remove(type);
		}
		else
		{
			storages.put(type, clean);
		}
	}

	public List<StoredItem> getStorage(StorageType type)
	{
		List<StoredItem> items = storages.get(type);
		return items == null ? new ArrayList<>() : new ArrayList<>(items);
	}

	public boolean hasStorage(StorageType type)
	{
		return storages.containsKey(type);
	}

	/** Storages that currently hold something, in tab order. */
	public List<StorageType> tabs()
	{
		List<StorageType> tabs = new ArrayList<>();
		for (StorageType type : StorageType.values())
		{
			if (storages.containsKey(type))
			{
				tabs.add(type);
			}
		}
		return tabs;
	}

	/** Everything combined, same item in several storages merged into one stack. */
	public List<StoredItem> allItems()
	{
		Map<Integer, Long> merged = new LinkedHashMap<>();
		for (StorageType type : StorageType.values())
		{
			for (StoredItem item : getStorage(type))
			{
				merged.merge(item.getItemId(), (long) item.getQuantity(), Long::sum);
			}
		}
		List<StoredItem> all = new ArrayList<>();
		for (Map.Entry<Integer, Long> entry : merged.entrySet())
		{
			all.add(new StoredItem(entry.getKey(), (int) Math.min(Integer.MAX_VALUE, entry.getValue())));
		}
		return all;
	}

	/** Which storages hold an item, with quantities, for the hover tooltip. */
	public Map<StorageType, Integer> locationsOf(int itemId)
	{
		Map<StorageType, Integer> locations = new EnumMap<>(StorageType.class);
		for (StorageType type : StorageType.values())
		{
			int total = 0;
			for (StoredItem item : getStorage(type))
			{
				if (item.getItemId() == itemId)
				{
					total += item.getQuantity();
				}
			}
			if (total > 0)
			{
				locations.put(type, total);
			}
		}
		return locations;
	}

	/** Distinct item stacks across all storages, like the bank's top-left count. */
	public int distinctCount()
	{
		return allItems().size();
	}

	public long totalValue(ToLongFunction<Integer> priceOf)
	{
		long total = 0;
		for (StoredItem item : allItems())
		{
			total += priceOf.applyAsLong(item.getItemId()) * item.getQuantity();
		}
		return total;
	}

	public static List<StoredItem> search(List<StoredItem> items, String query, Function<Integer, String> nameOf)
	{
		if (query == null || query.trim().isEmpty())
		{
			return new ArrayList<>(items);
		}
		String needle = query.trim().toLowerCase(Locale.ROOT);
		List<StoredItem> matches = new ArrayList<>();
		for (StoredItem item : items)
		{
			String name = nameOf.apply(item.getItemId());
			if (name != null && name.toLowerCase(Locale.ROOT).contains(needle))
			{
				matches.add(item);
			}
		}
		return matches;
	}

	/** Bank-style value: 264K, 112M, 1.2B. */
	public static String formatValue(long value)
	{
		if (value < 100_000)
		{
			return String.format(Locale.ROOT, "%,d", value);
		}
		if (value < 10_000_000)
		{
			return (value / 1_000) + "K";
		}
		if (value < 1_000_000_000)
		{
			return (value / 1_000_000) + "M";
		}
		long tenths = value / 100_000_000;
		return (tenths / 10) + "." + (tenths % 10) + "B";
	}

	/** Bank-style stack quantity: exact below 100K, then 100K / 10M style. */
	public static String formatQuantity(int quantity)
	{
		if (quantity < 100_000)
		{
			return Integer.toString(quantity);
		}
		if (quantity < 10_000_000)
		{
			return (quantity / 1_000) + "K";
		}
		return (quantity / 1_000_000) + "M";
	}

	/** Serialises one storage for per-profile persistence: "id:qty,id:qty". */
	public static String encode(List<StoredItem> items)
	{
		StringBuilder sb = new StringBuilder();
		for (StoredItem item : items)
		{
			if (sb.length() > 0)
			{
				sb.append(',');
			}
			sb.append(item.getItemId()).append(':').append(item.getQuantity());
		}
		return sb.toString();
	}

	public static List<StoredItem> decode(String encoded)
	{
		List<StoredItem> items = new ArrayList<>();
		if (encoded == null || encoded.isEmpty())
		{
			return items;
		}
		for (String part : encoded.split(","))
		{
			String[] pair = part.split(":");
			if (pair.length != 2)
			{
				continue;
			}
			try
			{
				int id = Integer.parseInt(pair[0].trim());
				int qty = Integer.parseInt(pair[1].trim());
				if (id > 0 && qty > 0)
				{
					items.add(new StoredItem(id, qty));
				}
			}
			catch (NumberFormatException ignored)
			{
				// skip corrupt entry
			}
		}
		return items;
	}
}
