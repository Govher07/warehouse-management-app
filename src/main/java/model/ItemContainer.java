package model;

import java.util.Map;

public interface ItemContainer {
    void addItem(Item item, int quantity);    // unified add/load
    int getQuantity(Item item);
    boolean hasItem(Item item);
    Map<Item, Integer> getContents();
}
