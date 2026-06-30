package model;

import java.util.Map;

public class Driver {

    private static final Item table = new Item("dining table");
    private static final Item chair = new Item("dining chair");

    public static void main(String[] args) {
        // Creating 2 different warehouses
        Warehouse w1 = createWarehouse("A", 100);
        Warehouse w2 = createWarehouse("B", 50);

        setupAssets(w1);

        System.out.println("--- Initial State (model.Warehouse A) ---");
        System.out.println("model.Order 'O-101' Ready on any truck? " + isOrderReadyOnAnyTruck(w1, "O-101"));

        // Receive items and partially load a truck
        receiveAndPartial(w1);

        // Finalize order and fully load the truck
        finalizeOrder(w1);

        System.out.println("\n--- Final State (model.Warehouse A) ---");
        System.out.println("model.Order 'O-101' Ready on any truck? " + isOrderReadyOnAnyTruck(w1, "O-101"));
    }

    private static Warehouse createWarehouse(String name, int shelfCapacity) {
        Warehouse wh = new Warehouse("WH-" + name);
        StorageLocation shelf = new StorageLocation(name + "-Shelf", shelfCapacity);
        wh.addStorage(shelf);

        // Add one delivery truck
        DeliveryTruck truck = new DeliveryTruck(name + "-Truck-1");
        wh.addTruck(truck);

        return wh;
    }

    private static void setupAssets(Warehouse wh) {
        Map<Item, Integer> sContents = Map.of(table, 15, chair, 40);
        Shipment s1 = new Shipment("S-201", sContents);
        wh.addShipment(s1);

        Map<Item, Integer> oRequirements = Map.of(table, 8, chair, 15);
        Order o1 = new Order("O-101", oRequirements);
        wh.addOrder(o1);

        System.out.println("Added model.Shipment S-201 (15 tables, 40 chairs) and model.Order O-101 (8 tables, 15 chairs).");

        // Assign order to truck
        wh.assignTruckToOrder("A-Truck-1", "O-101");
    }

    private static void receiveAndPartial(Warehouse wh) {
        String shipmentId = "S-201";
        String locationId = "A-Shelf";
        String truckId = "A-Truck-1";

        // Move items from shipment to storage
        wh.moveShipmentToStorage(shipmentId, locationId, table, 10);
        System.out.println("\nReceived 10 tables from " + shipmentId + " to " + locationId);

        wh.moveShipmentToStorage(shipmentId, locationId, chair, 15);
        System.out.println("Received 15 chairs from " + shipmentId + " to " + locationId);

        // Load partial quantities onto truck
        wh.moveFromStorageToTruck(locationId, truckId, table, 5);
        wh.moveFromStorageToTruck(locationId, truckId, chair, 5);
        System.out.println("Loaded 5 tables and 5 chairs onto Truck " + truckId);

        System.out.println("Truck ready? " + wh.isTruckReady(truckId));
    }

    private static void finalizeOrder(Warehouse wh) {
        String locationId = "A-Shelf";
        String truckId = "A-Truck-1";

        // Load remaining items onto truck
        wh.moveFromStorageToTruck(locationId, truckId, table, 3);
        wh.moveFromStorageToTruck(locationId, truckId, chair, 10);
        System.out.println("Loaded remaining 3 tables and 10 chairs onto Truck " + truckId);

        // Check truck readiness
        System.out.println("Truck ready now? " + wh.isTruckReady(truckId));

        // Send truck out
        wh.sendTruck(truckId);
        System.out.println("Truck " + truckId + " is out for delivery.");
    }

    // Helper method to check if a specific order is ready on its assigned truck
    private static boolean isOrderReadyOnAnyTruck(Warehouse wh, String orderId) {
        for (DeliveryTruck truck : wh.getTrucks().values()) {
            for (Order o : truck.getAssignedOrders()) {
                if (o.getOrderId().equals(orderId)) {
                    return truck.isReadyToDeliver();
                }
            }
        }
        return false;
    }

}
