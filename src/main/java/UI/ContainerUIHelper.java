package UI;
import model.*;
import javax.swing.*;
import java.awt.*;
import java.util.Map;

public class ContainerUIHelper {

    public static <T> JButton buildStoreButton(T container, boolean showStoreButton,
                                               holding holding, JLabel holdingLabel, ContainerUI<T> ui) {
        if (!showStoreButton) return null;

        JButton btn = new JButton("Store");
        btn.addActionListener(e -> {
            if (holding.isEmpty()) return;


            Map<Item, Integer> itemsCopy = Map.copyOf(holding.getItems());

            for (Map.Entry<Item, Integer> entry : itemsCopy.entrySet()) {
                Item item = entry.getKey();
                int qty = entry.getValue();


                ui.storeItem(container, item, qty);
            }

            holding.clear();
            holdingLabel.setText("Holding: (empty)");
            ui.refresh();
        });

        return btn;
    }

    public static <T> JPanel buildItemPanel(T container, Item item, int qty, boolean pickButton,
                                            holding holding, JLabel holdingLabel, ContainerUI<T> ui) {

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        JLabel lbl = new JLabel(qty + " " + item.itemName());
        JTextField tf = new JTextField(3);
        panel.add(lbl);
        panel.add(tf);

        if (pickButton) {
            JButton pick = new JButton("Pick");
            pick.setEnabled(false);  // disabled until valid input

            // Enable/disable based on input
            tf.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
                private void validateInput() {
                    try {
                        int amount = Integer.parseInt(tf.getText());
                        pick.setEnabled(amount > 0 && amount <= qty);
                    } catch (NumberFormatException e) {
                        pick.setEnabled(false);
                    }
                }

                @Override
                public void insertUpdate(javax.swing.event.DocumentEvent e) { validateInput(); }

                @Override
                public void removeUpdate(javax.swing.event.DocumentEvent e) { validateInput(); }

                @Override
                public void changedUpdate(javax.swing.event.DocumentEvent e) { validateInput(); }
            });

            // Pick action
            pick.addActionListener(e -> {
                int amt = Integer.parseInt(tf.getText());  // already validated
                holding.addItem(item, amt, container);
                holdingLabel.setText(holding.toString());
                ui.refresh();
            });

            panel.add(pick);
        }

        return panel;
    }
}
