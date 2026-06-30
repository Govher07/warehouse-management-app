package UI;

import model.*;
import persistence.DataManager;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class TruckUI extends ContainerUI<DeliveryTruck> {
    private StorageUI storageUI;
    private ShipmentUI shipmentUI;
    private DataManager dataManager;

    public TruckUI(SampleData data, holding holding, JLabel holdingLabel, StorageUI storageUI, ShipmentUI shipmentUI) {
        super(data, holding, holdingLabel);
        this.storageUI = storageUI;
        this.shipmentUI = shipmentUI;
        buildUI();
    }

    public void setDataManager(DataManager dm) {
        this.dataManager = dm;
    }

    @Override
    public void buildUI() {
        removeAll();
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        for (DeliveryTruck truck : getAllContainers()) {
            JPanel panel = new JPanel(new BorderLayout());
            panel.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
            panel.setMaximumSize(new Dimension(400, Integer.MAX_VALUE));

            JPanel top = new JPanel(new BorderLayout());
            JLabel title = new JLabel(getContainerID(truck), SwingConstants.CENTER);
            top.add(title, BorderLayout.CENTER);
            JButton store = ContainerUIHelper.buildStoreButton(truck, showStoreButton(), holding, holdingLabel, this);
            if(store != null) top.add(store, BorderLayout.EAST);
            panel.add(top, BorderLayout.NORTH);

            JPanel itemsPanel = new JPanel();
            itemsPanel.setLayout(new BoxLayout(itemsPanel, BoxLayout.Y_AXIS));
            itemsPanel.setOpaque(false);

            Map<Item, Integer> loaded = truck.getLoadedItems();
            Map<Item, Integer> needed = truck.getNeededItems();
            for (Map.Entry<Item, Integer> e : loaded.entrySet()) {
                Item item = e.getKey();
                int qty = e.getValue();
                int need = needed.getOrDefault(item, 0);
                JLabel lbl = new JLabel(need + " / " + qty + " " + item.itemName());
                lbl.setBorder(BorderFactory.createEmptyBorder(1, 10, 1, 5));
                itemsPanel.add(lbl);
            }

            panel.add(itemsPanel, BorderLayout.CENTER);
            add(panel);
            add(Box.createVerticalStrut(2));
        }
        revalidate();
        repaint();
    }

    @Override
    protected String getContainerID(DeliveryTruck t) { return t.getTruckId(); }

    @Override
    protected List<DeliveryTruck> getAllContainers() { return data.getTruckData(); }

    @Override
    protected Map<Item, Integer> getContents(DeliveryTruck t) { return t.getLoadedItems(); }

    @Override
    protected void storeItem(DeliveryTruck truck, Item item, int qty) {
        Object src = holding.getSrcContainer(item);


        if (src instanceof Shipment sh) {
            sh.deductItem(item, qty);
        }
        else if (src instanceof StorageLocation sl) {
            sl.deductItem(item, qty);
        } else if (src instanceof DeliveryTruck t) {
            t.loadItem(item, -qty);
        }


        // Add to truck
        truck.loadItem(item, qty);

        if (dataManager != null) {
            dataManager.logMove(src, truck, item, qty);
            dataManager.autoSave(data.getShipmentData(), data.getStorageData(), data.getTruckData());
        }

        // Refresh source UIs
        if (src instanceof StorageLocation && storageUI != null) {
            storageUI.refresh();
        }

        if (src instanceof Shipment && shipmentUI != null) {
            shipmentUI.refresh();
        }

        holding.getItems().remove(item);
    }





    @Override
    protected boolean showPickButton() { return false; }

    @Override
    protected boolean showStoreButton() { return true; }
}
