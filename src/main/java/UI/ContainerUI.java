package UI;

import model.*;
import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public abstract class ContainerUI<T> extends JPanel {
    protected holding holding;
    protected JLabel holdingLabel;
    protected SampleData data;

    public ContainerUI(SampleData data, holding holding, JLabel holdingLabel) {
        this.data = data;
        this.holding = holding;
        this.holdingLabel = holdingLabel;
    }

    protected abstract Map<Item, Integer> getContents(T container);
    protected abstract String getContainerID(T container);
    protected abstract void storeItem(T container, Item item, int qty);
    protected abstract boolean showPickButton();
    protected abstract boolean showStoreButton();
    protected abstract List<T> getAllContainers();

    public void buildUI() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        removeAll();

        for (T container : getAllContainers()) {
            JPanel panel = new JPanel();
            panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
            panel.setBackground(new Color(220, 220, 220));
            panel.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
            panel.setMaximumSize(new Dimension(400, Integer.MAX_VALUE));

            // Title
            JLabel title = new JLabel(getContainerID(container));
            title.setFont(new Font("Times New Roman", Font.BOLD, 14));
            title.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 5));
            panel.add(title);

            // Store button
            if (showStoreButton()) {
                JButton storeButton = ContainerUIHelper.buildStoreButton(
                        container,
                        true,
                        holding,
                        holdingLabel,
                        this
                );

                if (storeButton != null) {
                    panel.add(storeButton);
                }
            }
           /* if (showStoreButton()) {
                JButton storeButton = new JButton("Store");
                storeButton.addActionListener(e -> {
                    if (!holding.isEmpty()) {

                        Map<Item, Integer> itemsCopy = new HashMap<>(holding.getItems());
                        for (Map.Entry<Item, Integer> entry : itemsCopy.entrySet()) {
                            Item item = entry.getKey();
                            int qty = entry.getValue();

                            // storeItem handles deduction if needed
                            storeItem(container, item, qty);
                        }

                        holding.clear();
                        holdingLabel.setText("Holding: (empty)");
                        refresh();
                    }
                });

                JPanel topRightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
                topRightPanel.add(storeButton);
                panel.add(topRightPanel, BorderLayout.NORTH);
            }*/

            // Items
            for (Map.Entry<Item, Integer> entry : getContents(container).entrySet()) {
                Item item = entry.getKey();
                int qty = entry.getValue();

                JPanel itemPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
                JLabel itemLabel = new JLabel(qty + " " + item.itemName());
                JTextField itemField = new JTextField(2);
                itemPanel.add(itemLabel);
                itemPanel.add(itemField);

                // Pick button


               if (showPickButton()) {
                    JButton pickButton = new JButton("Pick");
                    pickButton.addActionListener(ev -> {
                        try {
                            int amount = Integer.parseInt(itemField.getText());
                            if (amount <= 0) {
                                JOptionPane.showMessageDialog(ContainerUI.this, "Amount must be positive");
                                return;
                            } else if (amount > qty) {
                                JOptionPane.showMessageDialog(ContainerUI.this, "Not enough quantity");
                                return;
                            }

                            holding.addItem(item, amount, container);
                            holdingLabel.setText(holding.toString());
                            refresh();
                        } catch (NumberFormatException ex) {
                            JOptionPane.showMessageDialog(ContainerUI.this, "Not a number.");
                        }
                    });
                    itemPanel.add(pickButton);
                }

                panel.add(itemPanel);
            }

            add(panel);
            add(Box.createVerticalStrut(3));
        }

        revalidate();
        repaint();
    }

    /**
     * Deduct items from a source container (Shipment, StorageLocation, DeliveryTruck)
     */
    protected void removeFromContainer(Object srcContainer, Item item, int quantity) {
        if (srcContainer instanceof Shipment s) {
            s.deductItem(item, quantity);
        } else if (srcContainer instanceof StorageLocation sl) {
            sl.deductItem(item, quantity);
        } else if (srcContainer instanceof DeliveryTruck t) {
            t.deductItem(item, quantity);
        } else {
            throw new IllegalArgumentException("Not a valid container");
        }
    }

    /**
     * Refresh UI
     */
    public void refresh() {
        buildUI();
    }
}
