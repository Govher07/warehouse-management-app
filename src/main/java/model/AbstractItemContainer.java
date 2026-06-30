package model;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

public abstract class AbstractItemContainer implements ItemContainer, Serializable {
    protected final Map<Item, Integer> items = new HashMap<>();

    @Override
    public int getQuantity(Item item) {
        return items.getOrDefault(item, 0);
    }

    @Override
    public boolean hasItem(Item item) {
        return items.containsKey(item);
    }

    @Override
    public Map<Item, Integer> getContents() {
        return Map.copyOf(items);
    }

    @Override
    public void addItem(Item item, int quantity) {
        if (item == null || quantity <= 0)
            throw new IllegalArgumentException("Invalid item or quantity.");
        items.put(item, getQuantity(item) + quantity);
    }
}
