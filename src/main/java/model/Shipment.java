package model;

import java.io.Serializable;
import java.util.Map;

public class Shipment extends AbstractItemContainer implements Deductible, Serializable {
    private static final long serialVersionUID = 1L;

    private final String shipmentId;

    public Shipment(String shipmentId, Map<Item, Integer> initialContent) {
        if (shipmentId == null || shipmentId.isEmpty())
            throw new IllegalArgumentException("model.Shipment ID cannot be empty");
        this.shipmentId = shipmentId;

        for (Map.Entry<Item, Integer> entry : initialContent.entrySet()) {
            if (entry.getValue() < 0)
                throw new IllegalArgumentException("Initial quantity cannot be negative");
            items.put(entry.getKey(), entry.getValue());
        }
    }

    @Override
    public void deductItem(Item item, int quantity) {
        if (item == null || quantity <= 0)
            throw new IllegalArgumentException("Invalid item or amount");
        if (!items.containsKey(item))
            throw new IllegalArgumentException("model.Item not found in shipment");
        int current = getQuantity(item);
        if (current < quantity)
            throw new IllegalArgumentException("Not enough quantity to deduct");
        int newQty = current - quantity;
        if (newQty == 0) items.remove(item);
        else items.put(item, newQty);
    }

    public String getShipmentId() { return shipmentId; }
}
