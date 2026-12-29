package com.uimbank;

import java.util.Objects;

/** One stack of items in one storage. */
public final class StoredItem
{
	private final int itemId;
	private final int quantity;

	public StoredItem(int itemId, int quantity)
	{
		this.itemId = itemId;
		this.quantity = quantity;
	}

	public int getItemId()
	{
		return itemId;
	}

	public int getQuantity()
	{
		return quantity;
	}

	@Override
	public boolean equals(Object o)
	{
		if (this == o)
		{
			return true;
		}
		if (!(o instanceof StoredItem))
		{
			return false;
		}
		StoredItem other = (StoredItem) o;
		return itemId == other.itemId && quantity == other.quantity;
	}

	@Override
	public int hashCode()
	{
		return Objects.hash(itemId, quantity);
	}

	@Override
	public String toString()
	{
		return itemId + ":" + quantity;
	}
}
