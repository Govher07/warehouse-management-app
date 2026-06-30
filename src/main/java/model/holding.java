package model;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

public class holding {
    private static final long serialVersionUID = 1L;

    private Map<Item, Integer> items;
    private Map<Item, Object> itemSources; // track source per item

    public holding() {
        items = new HashMap<>();
        itemSources = new HashMap<>();
    }

    public void addItem(Item item, int qty, Object src) {
        int available = 0;
        if(src instanceof Shipment s) available = s.getQuantity(item);
        else if(src instanceof StorageLocation sl) available = sl.getQuantity(item);
        else if(src instanceof DeliveryTruck t) available = t.getQuantity(item);

        // Not to allow holding more than available
        int currentHolding = items.getOrDefault(item, 0);
        int toAdd = Math.min(qty, available - currentHolding);
        if(toAdd <= 0) return;

        items.put(item, currentHolding + toAdd);
        itemSources.put(item, src);
    }


    public void clear() {
        items.clear();
        itemSources.clear();
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public Map<Item, Integer> getItems() {
        return items;
    }

    public Object getSrcContainer(Item item) {
        return itemSources.get(item); // get source for this item
    }

    @Override
    public String toString() {
        if (items.isEmpty()) return "Holding: (empty)";
        StringBuilder sb = new StringBuilder();
        items.forEach((item, qty) -> sb.append("Holding: ").append(qty).append(" ").append(item.itemName()).append(", "));
        return sb.substring(0, sb.length() - 2);
    }
}
