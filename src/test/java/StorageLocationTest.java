import model.Item;
import model.StorageLocation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StorageLocationTest {

    private StorageLocation storage;
    private final Item table = new Item("Table");
    private final Item chair = new Item("Chair");

    @BeforeEach
    void setup() {
        storage = new StorageLocation("Loc-001", 20);
    }

    // -- ADD --
    @Test
    void testAddNormal() {
        storage.addItem(table, 10);
        assertEquals(10, storage.getQuantity(table));
    }

    @Test
    void testAddExceedsCapacity() {
        storage.addItem(table, 15);
        Exception ex = assertThrows(IllegalArgumentException.class, () -> storage.addItem(chair, 10));
        assertTrue(ex.getMessage().contains("Not enough space"));
    }

    @Test
    void testAddNullItem() {
        Exception ex = assertThrows(IllegalArgumentException.class, () -> storage.addItem(null, 5));
        assertTrue(ex.getMessage().contains("Invalid item"));
    }

    @Test
    void testAddZeroOrNegativeAmount() {
        Exception ex1 = assertThrows(IllegalArgumentException.class, () -> storage.addItem(table, 0));
        Exception ex2 = assertThrows(IllegalArgumentException.class, () -> storage.addItem(table, -3));
        assertTrue(ex1.getMessage().contains("Invalid item"));
        assertTrue(ex2.getMessage().contains("Invalid item"));
    }

    @Test
    void testAddItemMultipleTimes() {
        storage.addItem(table, 5);
        storage.addItem(table, 3); // hit super.addItem branch that updates existing quantity
        assertEquals(8, storage.getQuantity(table));
    }

    @Test
    void testAddItemIncrementsExistingQuantity() {
        storage.addItem(table, 5);
        storage.addItem(table, 3); // now the total should be 8
        assertEquals(8, storage.getQuantity(table));
    }

    // --- DEDUCT ---
    @Test
    void testDeductNormal() {
        storage.addItem(table, 10);
        storage.deductItem(table, 5);
        assertEquals(5, storage.getQuantity(table));
    }

    @Test
    void testDeductExactRemovesItem() {
        storage.addItem(chair, 5);
        storage.deductItem(chair, 5);
        assertEquals(0, storage.getQuantity(chair));
    }

    @Test
    void testDeductNotEnoughQuantity() {
        storage.addItem(table, 5);
        Exception ex = assertThrows(IllegalArgumentException.class, () -> storage.deductItem(table, 10));
        assertTrue(ex.getMessage().contains("Not enough quantity"));
    }

    @Test
    void testDeductNullItem() {
        Exception ex = assertThrows(IllegalArgumentException.class, () -> storage.deductItem(null, 5));
        assertTrue(ex.getMessage().contains("Invalid deduction"));
    }

    @Test
    void testDeductZeroOrNegativeAmount() {
        storage.addItem(table, 5);
        Exception ex1 = assertThrows(IllegalArgumentException.class, () -> storage.deductItem(table, 0));
        Exception ex2 = assertThrows(IllegalArgumentException.class, () -> storage.deductItem(table, -2));
        assertTrue(ex1.getMessage().contains("Invalid deduction"));
        assertTrue(ex2.getMessage().contains("Invalid deduction"));
    }

    @Test
    void testDeductItemElseBranch() {
        storage.addItem(chair, 5);
        storage.deductItem(chair, 2); // hits the else branch (newQty != 0)
        assertEquals(3, storage.getQuantity(chair));
    }

    @Test
    void testDeductItemNotPresent() {
        Item sofa = new Item("Sofa");
        Exception ex = assertThrows(IllegalArgumentException.class, () -> storage.deductItem(sofa, 1));
        assertTrue(ex.getMessage().contains("Item not found"));
    }

    // --- AVAILABLE SPACE ---
    @Test
    void testAvailableSpace() {
        storage.addItem(table, 7);
        storage.addItem(chair, 5);
        assertEquals(8, storage.availableSpace());
    }

    @Test
    void testAvailableSpaceEmpty() {
        assertEquals(20, storage.availableSpace());
    }

    // --- CONSTRUCTOR EDGE CASE ---
    @Test
    void testConstructorInvalidCapacity() {
        Exception ex = assertThrows(IllegalArgumentException.class, () -> new StorageLocation("Loc-002", 0));
        assertTrue(ex.getMessage().contains("Capacity must be positive"));
    }

    // --- GETTER ---
    @Test
    void testGetLocationId() {
        StorageLocation loc = new StorageLocation("Loc-003", 15);
        assertEquals("Loc-003", loc.getLocationId());
    }
}
