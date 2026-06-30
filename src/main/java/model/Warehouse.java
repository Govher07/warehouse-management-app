package model;

import java.io.Serializable;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class Warehouse implements Serializable {
    private final String name;
    private final Map<String, Shipment> shipments = new HashMap<>();
    private final Map<String, StorageLocation> locations = new HashMap<>();
    private final Map<String, Order> orders = new HashMap<>();
    private final Map<String, DeliveryTruck> trucks = new HashMap<>();

    public Warehouse(String name) {
        if (name == null || name.isEmpty())
            throw new IllegalArgumentException("model.Warehouse name cannot be empty.");
        this.name = name;
    }

    public void addShipment(Shipment s) { shipments.put(s.getShipmentId(), s); }
    public void addStorage(StorageLocation loc) { locations.put(loc.getLocationId(), loc); }
    public void addOrder(Order o) { orders.put(o.getOrderId(), o); }
    public void addTruck(DeliveryTruck t) { trucks.put(t.getTruckId(), t); }

    public void moveShipmentToStorage(String shipmentId, String locationId, Item item, int qty) {
        Shipment s = shipments.get(shipmentId);
        StorageLocation loc = locations.get(locationId);
        if (s == null || loc == null)
            throw new IllegalArgumentException("Invalid IDs.");
        s.deductItem(item, qty);
        loc.addItem(item, qty);
    }

    public void moveFromStorageToTruck(String locationId, String truckId, Item item, int qty) {
        StorageLocation loc = locations.get(locationId);
        DeliveryTruck truck = trucks.get(truckId);
        if (loc == null || truck == null)
            throw new IllegalArgumentException("Invalid IDs.");
        loc.deductItem(item, qty);
        truck.loadItem(item, qty);
    }

    public void assignTruckToOrder(String truckId, String orderId) {
        DeliveryTruck truck = trucks.get(truckId);
        Order order = orders.get(orderId);
        if (truck == null || order == null)
            throw new IllegalArgumentException("Invalid truck or order ID.");
        truck.assignOrder(order);
    }

    public void sendTruck(String truckId) {
        DeliveryTruck truck = trucks.get(truckId);
        if (truck == null)
            throw new IllegalArgumentException("Truck not found.");
        truck.sendOut();
        System.out.println("Truck " + truckId + " sent for delivery.");
    }

    public void markTruckReturned(String truckId) {
        DeliveryTruck truck = trucks.get(truckId);
        if (truck == null)
            throw new IllegalArgumentException("Truck not found.");
        truck.returnFromDelivery();
        System.out.println("Truck " + truckId + " returned from delivery.");
    }

    public boolean isTruckReady(String truckId) {
        DeliveryTruck t = trucks.get(truckId);
        if (t == null)
            throw new IllegalArgumentException("Truck not found.");
        return t.isReadyToDeliver();
    }

    public Map<String, DeliveryTruck> getTrucks() {
        return Collections.unmodifiableMap(trucks);
    }

}
