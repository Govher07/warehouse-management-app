package model;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class Order {

    public enum Status { PENDING, ASSIGNED, OUT_FOR_DELIVERY, DELIVERED }

    private final String orderId;
    private final Map<Item, Integer> orderedItems;
    private Status status;
    private DeliveryTruck assignedTruck;

    public Order(String orderId) {
        this(orderId, new HashMap<>());
    }

    public Order(String orderId, Map<Item, Integer> initialItems) {
        if (orderId == null || initialItems == null)
            throw new IllegalArgumentException("model.Order ID and items cannot be null");
        this.orderId = orderId;
        this.orderedItems = new HashMap<>(initialItems);
        this.status = Status.PENDING;
    }


    public String getOrderId() {
        return orderId;
    }

    public void addItem(Item item, int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive");
        orderedItems.put(item, orderedItems.getOrDefault(item, 0) + quantity);
    }

    public Map<Item, Integer> getOrderedItems() {
        return Collections.unmodifiableMap(orderedItems);
    }

    public int getQuantity(Item item) {
        return orderedItems.getOrDefault(item, 0);
    }

    public Status getStatus() {
        return status;
    }

    public void assignToTruck(DeliveryTruck truck) {
        if (truck == null) throw new IllegalArgumentException("Truck cannot be null");
        this.assignedTruck = truck;
        this.status = Status.ASSIGNED;
    }

    public DeliveryTruck getAssignedTruck() {
        return assignedTruck;
    }

    public void markOutForDelivery() {
        this.status = Status.OUT_FOR_DELIVERY;
    }

    public void markDelivered() {
        this.status = Status.DELIVERED;
    }
}

