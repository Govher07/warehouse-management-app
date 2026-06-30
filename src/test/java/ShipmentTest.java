import model.Item;
import model.Shipment;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ShipmentTest {

    private final Item table = new Item("Table");
    private final Item chair = new Item("Chair");

    // --- Constructor tests ---
    @Test
    void testConstructorValid() {
        Shipment s = new Shipment("S-001", Map.of(table, 10, chair, 5));
        assertEquals("S-001", s.getShipmentId());
        assertEquals(10, s.getQuantity(table));
        assertEquals(5, s.getQuantity(chair));
    }

    @Test
    void testConstructorNullId() {
        Exception ex = assertThrows(IllegalArgumentException.class, () -> new Shipment(null, Map.of()));
        assertTrue(ex.getMessage().contains("model.Shipment ID cannot be empty"));
    }

    @Test
    void testConstructorEmptyId() {
        Exception ex = assertThrows(IllegalArgumentException.class, () -> new Shipment("", Map.of()));
        assertTrue(ex.getMessage().contains("model.Shipment ID cannot be empty"));
    }

    @Test
    void testConstructorNegativeQuantity() {
        Exception ex = assertThrows(IllegalArgumentException.class,
                () -> new Shipment("S-001", Map.of(table, -1)));
        assertTrue(ex.getMessage().contains("Initial quantity cannot be negative"));
    }

    // --- Deduct method tests ---
    @Test
    void testDeductNormal() {
        Shipment s = new Shipment("S-001", Map.of(table, 10));
        s.deductItem(table, 5);
        assertEquals(5, s.getQuantity(table));
    }

    @Test
    void testDeductExactRemovesItem() {
        Shipment s = new Shipment("S-001", Map.of(table, 5));
        s.deductItem(table, 5);
        assertEquals(0, s.getQuantity(table));
    }

    @Test
    void testDeductItemNull() {
        Shipment s = new Shipment("S-001", Map.of(table, 5));
        Exception ex = assertThrows(IllegalArgumentException.class, () -> s.deductItem(null, 1));
        assertTrue(ex.getMessage().contains("Invalid item or amount"));
    }

    @Test
    void testDeductAmountZero() {
        Shipment s = new Shipment("S-001", Map.of(table, 5));
        Exception ex = assertThrows(IllegalArgumentException.class, () -> s.deductItem(table, 0));
        assertTrue(ex.getMessage().contains("Invalid item or amount"));
    }

    @Test
    void testDeductNotInShipment() {
        Shipment s = new Shipment("S-001", Map.of(table, 5));
        Item chair = new Item("Chair");
        Exception ex = assertThrows(IllegalArgumentException.class, () -> s.deductItem(chair, 1));
        assertTrue(ex.getMessage().contains("model.Item not found"));
    }

    @Test
    void testDeductMoreThanAvailable() {
        Shipment s = new Shipment("S-001", Map.of(table, 5));
        Exception ex = assertThrows(IllegalArgumentException.class, () -> s.deductItem(table, 10));
        assertTrue(ex.getMessage().contains("Not enough quantity"));
    }

    // --- Getter ---
    @Test
    void testGetShipmentId() {
        Shipment s = new Shipment("S-001", Map.of());
        assertEquals("S-001", s.getShipmentId());
    }
}
