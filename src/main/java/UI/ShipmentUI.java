package UI;

import model.*;
import persistence.DataManager;

import javax.swing.*;
import java.util.List;
import java.util.Map;

public class ShipmentUI extends ContainerUI<Shipment> {
    private DataManager dataManager;

    public ShipmentUI(SampleData data, holding holding, JLabel holdingLabel) {
        super(data, holding, holdingLabel);
        buildUI();
    }

    public void setDataManager(DataManager dm) {
        this.dataManager = dm;
    }

    @Override
    protected List<Shipment> getAllContainers() {
        return data.getShipmentData();
    }

    @Override
    protected String getContainerID(Shipment container) {
        return container.getShipmentId();
    }

    @Override
    protected Map<Item, Integer> getContents(Shipment container) {
        return container.getContents();
    }

    @Override
    protected void storeItem(Shipment container, Item item, int qty) {
        // Shipments cannot store items
        JOptionPane.showMessageDialog(this, "Cannot store items into a shipment!");
    }

    @Override
    protected void removeFromContainer(Object srcContainer, Item item, int quantity) {
        // Only add to holding, without deducting
        holding.addItem(item, quantity, srcContainer);

        holdingLabel.setText("Holding: " + holding.toString());
    }


    @Override
    protected boolean showPickButton() { return true; }

    @Override
    protected boolean showStoreButton() { return false; }
}
