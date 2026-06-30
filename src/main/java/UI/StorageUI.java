package UI;

import model.*;
import persistence.DataManager;

import javax.swing.*;
import java.util.List;
import java.util.Map;

public class StorageUI extends ContainerUI<StorageLocation> {
    private ShipmentUI shipmentUI;
    private DataManager dataManager;

    public StorageUI(SampleData data, holding holding, JLabel holdingLabel, ShipmentUI shipmentUI) {
        super(data, holding, holdingLabel);
        this.shipmentUI = shipmentUI;
        buildUI();
    }

    public void setDataManager(DataManager dm) {
        this.dataManager = dm;
    }

    @Override
    protected List<StorageLocation> getAllContainers() {
        return data.getStorageData();
    }

    @Override
    protected String getContainerID(StorageLocation container) {
        return container.getLocationId();
    }

    @Override
    protected Map<Item, Integer> getContents(StorageLocation container) {
        return container.getContents();
    }

    @Override
    protected void storeItem(StorageLocation dest, Item item, int qty) {
        Object src = holding.getSrcContainer(item);

        // Only deduct from StorageLocation or Truck now
        if (src instanceof Shipment sh) {
            sh.deductItem(item, qty);
        }
        else if (src instanceof StorageLocation sl) {
            sl.deductItem(item, qty);
        } else if (src instanceof DeliveryTruck t) {
            t.loadItem(item, -qty); // negative load to deduct
        }

        // Add to destination storage
        dest.addItem(item, qty);

        // Log move and autosave
        if (dataManager != null) {
            dataManager.logMove(src, dest, item, qty);
            dataManager.autoSave(data.getShipmentData(), data.getStorageData(), data.getTruckData());
        }

        // Refresh shipment UI if needed
        if (src instanceof Shipment && shipmentUI != null) {
            shipmentUI.refresh();
        }

        // Remove from holding
        holding.getItems().remove(item);
        holding.getSrcContainer(item); // optional clear
    }




    @Override
    protected boolean showPickButton() { return true; }

    @Override
    protected boolean showStoreButton() { return true; }
}
