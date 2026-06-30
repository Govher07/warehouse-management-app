package model;

import java.io.Serializable;

public class StorageLocation extends AbstractItemContainer implements Deductible, Serializable {
    private static final long serialVersionUID = 1L;

    private final String locationId;
    private final int maxCapacity;

    public StorageLocation(String locationId, int capacity) {
        if (capacity <= 0)
            throw new IllegalArgumentException("Capacity must be positive.");
        this.locationId = locationId;
        this.maxCapacity = capacity;
    }

    public int availableSpace() {
        return maxCapacity - items.values().stream().mapToInt(Integer::intValue).sum();
    }

    @Override
    public void addItem(Item item, int quantity) {
        if (item == null || quantity <= 0)
            throw new IllegalArgumentException("Invalid item");
        if (availableSpace() < quantity)
            throw new IllegalArgumentException("Not enough space in " + locationId);
        super.addItem(item, quantity);
    }

    @Override
    public void deductItem(Item item, int quantity) {
        if (item == null || quantity <= 0)
            throw new IllegalArgumentException("Invalid deduction");
        if (!items.containsKey(item))
            throw new IllegalArgumentException("Item not found in storage.");
        int current = getQuantity(item);
        if (current < quantity)
            throw new IllegalArgumentException("Not enough quantity to deduct.");
        int newQty = current - quantity;
        if (newQty == 0) items.remove(item);
        else items.put(item, newQty);
    }

    public String getLocationId() { return locationId; }


}
