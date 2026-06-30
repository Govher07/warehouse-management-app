package model;

import java.io.Serializable;

public record Item(String itemName) implements Serializable {
    // The record automatically provides:
    // 1. A final field for itemName
    // 2. A public constructor
    // 3. A public accessor method (itemName())
    // 4. Correct implementations for equals(), hashCode(), and toString()

    public Item{
        if(itemName == null || itemName.isEmpty()){
            throw new IllegalArgumentException("model.Item name cannot be null or empty. Please provide" +
                    "proper name.Thank you!");
        }
    }
}

