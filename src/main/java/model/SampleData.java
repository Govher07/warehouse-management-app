package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SampleData implements Serializable {

    private final List<Shipment> shipments;
    private final List<StorageLocation> storages;
    private final List<DeliveryTruck> trucks;


    public SampleData() {
        this.shipments = createShipmentData();
        this.storages = createStorageData();
        this.trucks = createTruckData();
    }

    public SampleData(List<Shipment> shipments, List<StorageLocation> storages, List<DeliveryTruck> trucks) {
        this.shipments = shipments;
        this.storages = storages;
        this.trucks = trucks;
    }



    // -------------------------------
    // SHIPMENTS
    // -------------------------------
    private List<Shipment> createShipmentData() {
        final List<Shipment> shipments = new ArrayList<>();

        // Shipment 1
        Map<Item, Integer> content_Sh101 = new HashMap<>();
        content_Sh101.put(new Item("Dining Table"), 7);
        content_Sh101.put(new Item("Chair"), 42);
        shipments.add(new Shipment("Sh 101", content_Sh101));

        // Shipment 2
        Map<Item, Integer> content_Sh102 = new HashMap<>();
        content_Sh102.put(new Item("Couch"), 10);
        content_Sh102.put(new Item("TV"), 34);
        content_Sh102.put(new Item("Coffee Table"), 22);
        shipments.add(new Shipment("Sh 102", content_Sh102));

        // Shipment 3
        Map<Item, Integer> content_Sh103 = new HashMap<>();
        content_Sh103.put(new Item("Book"), 123);
        content_Sh103.put(new Item("Mirror"), 5);
        content_Sh103.put(new Item("Shoe rack"), 4);
        shipments.add(new Shipment("Sh 103", content_Sh103));

        // Shipment 4
        Map<Item, Integer> content_Sh104 = new HashMap<>();
        content_Sh104.put(new Item("Umbrella"), 12);
        content_Sh104.put(new Item("Bench"), 5);
        shipments.add(new Shipment("Sh 104", content_Sh104));

        return shipments;
    }

    public List<Shipment> getShipmentData() {
        return shipments;
    }

    // -------------------------------
    // STORAGE LOCATIONS
    // -------------------------------
    private List<StorageLocation> createStorageData() {
        List<StorageLocation> storages = new ArrayList<>();

        StorageLocation rackA = new StorageLocation("Rack A", 280);
        rackA.addItem(new Item("Chair"), 21);
        rackA.addItem(new Item("TV"), 45);
        rackA.addItem(new Item("Coffee Table"), 34);
        rackA.addItem(new Item("Book"), 154);
        storages.add(rackA);

        StorageLocation rackB = new StorageLocation("Rack B", 235);
        rackB.addItem(new Item("Dining Table"), 16);
        rackB.addItem(new Item("Couch"), 55);
        rackB.addItem(new Item("Umbrella"), 123);
        storages.add(rackB);

        StorageLocation rackC = new StorageLocation("Rack C", 122);
        rackC.addItem(new Item("Mirror"), 56);
        rackC.addItem(new Item("Shoe rack"), 27);
        rackC.addItem(new Item("Bench"), 17);
        storages.add(rackC);

        return storages;
    }

    public List<StorageLocation> getStorageData() {
        return storages;
    }

    // -------------------------------
    //  DELIVERY TRUCKS
    // -------------------------------
    private List<DeliveryTruck> createTruckData() {
        List<DeliveryTruck> trucks = new ArrayList<>();
        DeliveryTruck Tr1 = new DeliveryTruck("Truck 1");
        Tr1.loadItem(new Item("Chair"), 21);
        Tr1.loadItem(new Item("Book"), 5);
        trucks.add(Tr1);

        DeliveryTruck Tr2 = new DeliveryTruck("Truck 2");
        Tr2.loadItem(new Item("Coffee Table"), 19);
        Tr2.loadItem(new Item("TV"), 1);
        Tr2.loadItem(new Item("Mirror"), 2);
        trucks.add(Tr2);

        return trucks;
    }

    public List<DeliveryTruck> getTruckData() {
        return trucks;
    }
}
