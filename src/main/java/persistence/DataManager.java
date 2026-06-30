package persistence;

import model.*;
import java.io.*;
import java.util.List;


public class DataManager {
    private final File folder;
    private final File auditLog;

    public DataManager(String folderPath) {
        this.folder = new File(folderPath);
        if (!folder.exists()) folder.mkdirs();

        this.auditLog = new File(folder, "audit.log");
        try {
            if (!auditLog.exists()) auditLog.createNewFile();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public File getFolder() {
        return folder;
    }


    // SAVE METHODS
    public void saveShipments(List<Shipment> shipments) {
        File file = new File(folder, "shipments.dat");
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
            oos.writeObject(shipments);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void saveStorage(List<StorageLocation> storages) {
        File file = new File(folder, "storages.dat");
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
            oos.writeObject(storages);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void saveTrucks(List<DeliveryTruck> trucks) {
        File file = new File(folder, "trucks.dat");
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
            oos.writeObject(trucks);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    // LOAD METHODS
    @SuppressWarnings("unchecked")
    public List<Shipment> loadShipments() throws IOException, ClassNotFoundException {
        File file = new File(folder, "shipments.dat");
        if (!file.exists()) return List.of();
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            return (List<Shipment>) ois.readObject();
        }
    }

    @SuppressWarnings("unchecked")
    public List<StorageLocation> loadStorage() throws IOException, ClassNotFoundException {
        File file = new File(folder, "storages.dat");
        if (!file.exists()) return List.of();
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            return (List<StorageLocation>) ois.readObject();
        }
    }

    @SuppressWarnings("unchecked")
    public List<DeliveryTruck> loadTrucks() throws IOException, ClassNotFoundException {
        File file = new File(folder, "trucks.dat");
        if (!file.exists()) return List.of();
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            return (List<DeliveryTruck>) ois.readObject();
        }
    }


    // AUDIT LOG
    public void logMove(Object from, Object to, Item item, int qty) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(auditLog, true))) {
            String fromId = getContainerId(from);
            String toId = getContainerId(to);
            pw.printf("Moved %d %s from %s to %s%n", qty, item.itemName(), fromId, toId);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private String getContainerId(Object container) {
        if (container instanceof Shipment s) return s.getShipmentId();
        if (container instanceof StorageLocation sl) return sl.getLocationId();
        if (container instanceof DeliveryTruck t) return t.getTruckId();
        return "Unknown";
    }


    // AUTO-SAVE
    public void autoSave(List<Shipment> shipments, List<StorageLocation> storages, List<DeliveryTruck> trucks) {
        saveShipments(shipments);
        saveStorage(storages);
        saveTrucks(trucks);
    }
}
