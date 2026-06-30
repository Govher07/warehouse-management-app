package model;

import java.io.Serializable;
import java.util.*;

public class DeliveryTruck extends AbstractItemContainer implements Serializable{
    private static final long serialVersionUID = 1L;

    private final String truckId;
    private final List<Order> assignedOrders;
    private boolean outForDelivery;

    public DeliveryTruck(String truckId) {
        if (truckId == null || truckId.isEmpty())
            throw new IllegalArgumentException("Invalid truck parameters.");
        this.truckId = truckId;
        this.assignedOrders = new ArrayList<>();
        this.outForDelivery = false;
    }

    public void loadItem(Item item, int quantity) {
        if (item == null || quantity <= 0)
            throw new IllegalArgumentException("Invalid item or quantity.");
        items.put(item, getQuantity(item) + quantity);
    }

    public void deductItem(Item item, int qty) {
        int current = items.getOrDefault(item, 0);
        if (qty > current) {
            throw new IllegalArgumentException("Not enough quantity to deduct.");
        }
        if (qty == current) {
            items.remove(item);
        } else {
            items.put(item, current - qty);
        }
    }


    public void assignOrder(Order order) {
        if (order == null)
            throw new IllegalArgumentException("Order cannot be null.");
        assignedOrders.add(order);
    }

    public boolean isReadyToDeliver() {
        if (assignedOrders.isEmpty()) return false;
        for (Order order : assignedOrders) {
            for (Map.Entry<Item, Integer> entry : order.getOrderedItems().entrySet()) {
                if (getQuantity(entry.getKey()) < entry.getValue()) {
                    return false;
                }
            }
        }
        return true;
    }

    public void sendOut() {
        if (!isReadyToDeliver())
            throw new IllegalStateException("Truck not ready for delivery.");
        outForDelivery = true;
    }

    public void returnFromDelivery() {
        if (!outForDelivery)
            throw new IllegalStateException("Truck is not out for delivery.");
        outForDelivery = false;
        assignedOrders.clear();
        items.clear();
    }

    /** Items currently loaded on this truck */
    public Map<Item, Integer> getLoadedItems() {
        return Map.copyOf(items);
    }

    /** Aggregate of all items required by assigned orders */
    public Map<Item, Integer> getNeededItems() {
        Map<Item, Integer> needed = new HashMap<>();
        for (Order order : assignedOrders) {
            for (Map.Entry<Item, Integer> entry : order.getOrderedItems().entrySet()) {
                needed.merge(entry.getKey(), entry.getValue(), Integer::sum);
            }
        }
        return needed;
    }

    public boolean isOutForDelivery() { return outForDelivery; }
    public String getTruckId() { return truckId; }
    public List<Order> getAssignedOrders() { return List.copyOf(assignedOrders); }
}
