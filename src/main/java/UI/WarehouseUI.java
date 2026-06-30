package UI;

import model.*;
import persistence.DataManager;
import javax.swing.*;
import java.util.List;
import java.awt.FlowLayout;
import java.awt.BorderLayout;


public class WarehouseUI extends JFrame {
    private holding holding;
    private JLabel holdingLabel;
    private ShipmentUI shipmentUI;
    private StorageUI storageUI;
    private TruckUI truckUI;
    private static DataManager dataManager;

    public WarehouseUI(SampleData data) {
        super("Warehouse App");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);

        holding = new holding();
        holdingLabel = new JLabel("Holding: (empty)");

        // Bottom holding panel
        JPanel holdingPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        holdingPanel.add(holdingLabel);
        add(holdingPanel, BorderLayout.SOUTH);

        // Tabs
        JTabbedPane tabs = new JTabbedPane();

        // Shipment UI
        shipmentUI = new ShipmentUI(data, holding, holdingLabel);
        shipmentUI.setDataManager(dataManager);
        tabs.addTab("Shipments", shipmentUI);

        // Storage UI
        storageUI = new StorageUI(data, holding, holdingLabel, shipmentUI);
        storageUI.setDataManager(dataManager);
        tabs.addTab("Storage", storageUI);

        // Truck UI
        truckUI = new TruckUI(data, holding, holdingLabel, storageUI, shipmentUI);
        truckUI.setDataManager(dataManager);
        tabs.addTab("Trucks", truckUI);

        add(tabs, BorderLayout.CENTER);
        setVisible(true);
    }

    public static void setDataManager(DataManager dm) { dataManager = dm; }
    public static DataManager getDataManager() { return dataManager; }

    public static void main(String[] args) {
        DataManager dm = new DataManager("data");
        setDataManager(dm);

        SampleData loadedData;
        try {
            List<Shipment> shipments = dm.loadShipments();
            List<StorageLocation> storages = dm.loadStorage();
            List<DeliveryTruck> trucks = dm.loadTrucks();

            // If files were empty, fallback to sample data
            if (shipments.isEmpty() && storages.isEmpty() && trucks.isEmpty()) {
                loadedData = new SampleData(); // default sample
            } else {
                loadedData = new SampleData(shipments, storages, trucks);
            }
        } catch (Exception e) {
            e.printStackTrace();
            loadedData = new SampleData(); // fallback
        }

        final SampleData dataForUI = loadedData;
        SwingUtilities.invokeLater(() -> new WarehouseUI(dataForUI));
    }


}
