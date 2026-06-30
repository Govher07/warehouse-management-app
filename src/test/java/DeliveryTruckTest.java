import model.DeliveryTruck;
import model.Item;
import model.Order;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class DeliveryTruckTest {

    private DeliveryTruck truck;
    private final Item table = new Item("Table");
    private final Item chair = new Item("Chair");
    private Order order1;
    private Order order2;

    @BeforeEach
    void setup() {
        truck = new DeliveryTruck("Truck-01");
        order1 = new Order("O-101", Map.of(table, 5));
        order2 = new Order("O-102", Map.of(chair, 5));
    }

    // ------------------- loadItem tests -------------------
    @Test
    void testLoadItemNormal() {
        truck.loadItem(table, 5);
        assertEquals(5, truck.getQuantity(table));
    }

    @Test
    void testLoadItemMultipleTimes() {
        truck.loadItem(table, 2);
        truck.loadItem(table, 3);
        assertEquals(5, truck.getQuantity(table));
    }

    @Test
    void testLoadItemInvalidParameters() {
        assertThrows(IllegalArgumentException.class, () -> truck.loadItem(null, 5));
        assertThrows(IllegalArgumentException.class, () -> truck.loadItem(table, 0));
        assertThrows(IllegalArgumentException.class, () -> truck.loadItem(table, -1));
    }

    // ------------------- assignOrder tests -------------------
    @Test
    void testAssignOrderNormal() {
        truck.assignOrder(order1);
        assertTrue(truck.getAssignedOrders().contains(order1));
    }

    @Test
    void testAssignOrderNull() {
        assertThrows(IllegalArgumentException.class, () -> truck.assignOrder(null));
    }

    // ------------------- isReadyToDeliver tests -------------------
    @Test
    void testIsReadyToDeliverNoOrders() {
        assertFalse(truck.isReadyToDeliver());
    }

    @Test
    void testIsReadyToDeliverPartialItemsSingleOrder() {
        truck.assignOrder(order1);
        truck.loadItem(table, 3); // less than required 5
        assertFalse(truck.isReadyToDeliver());
    }

    @Test
    void testIsReadyToDeliverFullItemsSingleOrder() {
        truck.assignOrder(order1);
        truck.loadItem(table, 5);
        assertTrue(truck.isReadyToDeliver());
    }

    @Test
    void testIsReadyToDeliverPartialItemsMultipleOrders() {
        Order multiOrder1 = new Order("O-201", Map.of(table, 3, chair, 2));
        Order multiOrder2 = new Order("O-202", Map.of(table, 2, chair, 3));

        truck.assignOrder(multiOrder1);
        truck.assignOrder(multiOrder2);

        truck.loadItem(table, 2); // table < 3 for order1
        truck.loadItem(chair, 1); // chair < 2 for order1
        assertFalse(truck.isReadyToDeliver());
    }

    @Test
    void testIsReadyToDeliverAllItemsMultipleOrders() {
        Order multiOrder1 = new Order("O-203", Map.of(table, 3, chair, 2));
        Order multiOrder2 = new Order("O-204", Map.of(table, 2, chair, 3));

        truck.assignOrder(multiOrder1);
        truck.assignOrder(multiOrder2);

        truck.loadItem(table, 5);
        truck.loadItem(chair, 5);
        assertTrue(truck.isReadyToDeliver());
    }

    // ------------------- sendOut tests -------------------
    @Test
    void testSendOutWhenReady() {
        truck.loadItem(table, 5);
        truck.assignOrder(order1);
        truck.sendOut();
        assertTrue(truck.isOutForDelivery());
    }

    @Test
    void testSendOutWhenNotReady() {
        truck.assignOrder(order1);
        Exception ex = assertThrows(IllegalStateException.class, truck::sendOut);
        assertTrue(ex.getMessage().contains("not ready"));
    }

    // ------------------- returnFromDelivery tests -------------------
    @Test
    void testReturnFromDeliveryNormal() {
        truck.loadItem(table, 5);
        truck.assignOrder(order1);
        truck.sendOut();
        truck.returnFromDelivery();
        assertFalse(truck.isOutForDelivery());
        assertEquals(0, truck.getQuantity(table));
        assertTrue(truck.getAssignedOrders().isEmpty());
    }

    @Test
    void testReturnFromDeliveryWhenNotOut() {
        Exception ex = assertThrows(IllegalStateException.class, truck::returnFromDelivery);
        assertTrue(ex.getMessage().contains("not out for delivery"));
    }

    @Test
    void testGetQuantityNonexistentItem() {
        Item sofa = new Item("Sofa");
        assertEquals(0, truck.getQuantity(sofa));
    }

    @Test
    void testGetLoadedItemsEmpty() {
        assertTrue(truck.getLoadedItems().isEmpty());
    }

    @Test
    void testGetLoadedItemsNonEmpty() {
        truck.loadItem(table, 5);
        Map<Item, Integer> loaded = truck.getLoadedItems();
        assertEquals(5, loaded.get(table));
    }

    @Test
    void testGetNeededItemsEmpty() {
        assertTrue(truck.getNeededItems().isEmpty());
    }

    @Test
    void testGetNeededItemsNonEmpty() {
        truck.assignOrder(order1);
        Map<Item, Integer> needed = truck.getNeededItems();
        assertEquals(5, needed.get(table));
    }


    // ------------------- Constructor tests -------------------
    @Test
    void testConstructorInvalidTruckId() {
        assertThrows(IllegalArgumentException.class, () -> new DeliveryTruck(null));
        assertThrows(IllegalArgumentException.class, () -> new DeliveryTruck(""));
    }

}
