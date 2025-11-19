package ar.uba.fi.ingsoft1.buffet.orders.purchasables;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;


public class OrderPurchasableIdTest {

    @Test
    void testNoArgsConstructor() {
        OrderPurchasableId id = new OrderPurchasableId();
        assertNotNull(id);
    }

    @Test
    void testAllArgsConstructor() {
        OrderPurchasableId id = new OrderPurchasableId(1L, 2L);
        assertNotNull(id);
    }

    @Test
    void testEqualsSameObject() {
        OrderPurchasableId id1 = new OrderPurchasableId(1L, 10L);
        assertEquals(id1, id1);
    }

    @Test
    void testEqualsEqualObjects() {
        OrderPurchasableId id1 = new OrderPurchasableId(1L, 10L);
        OrderPurchasableId id2 = new OrderPurchasableId(1L, 10L);
        assertEquals(id1, id2);
        assertEquals(id2, id1);
    }

    @Test
    void testEqualsDifferentOrderId() {
        OrderPurchasableId id1 = new OrderPurchasableId(1L, 10L);
        OrderPurchasableId id2 = new OrderPurchasableId(2L, 10L);
        assertNotEquals(id1, id2);
    }

    @Test
    void testEqualsDifferentPurchasableId() {
        OrderPurchasableId id1 = new OrderPurchasableId(1L, 10L);
        OrderPurchasableId id2 = new OrderPurchasableId(1L, 20L);
        assertNotEquals(id1, id2);
    }

    @Test
    void testEqualsNull() {
        OrderPurchasableId id1 = new OrderPurchasableId(1L, 10L);
        assertNotEquals(null, id1);
    }

    @Test
    void testEqualsDifferentType() {
        OrderPurchasableId id1 = new OrderPurchasableId(1L, 10L);
        assertNotEquals(new Object(), id1);
    }

    @Test
    void testHashCodeSameObject() {
        OrderPurchasableId id1 = new OrderPurchasableId(1L, 10L);
        assertEquals(id1.hashCode(), id1.hashCode());
    }

    @Test
    void testHashCodeEqualObjects() {
        OrderPurchasableId id1 = new OrderPurchasableId(1L, 10L);
        OrderPurchasableId id2 = new OrderPurchasableId(1L, 10L);
        assertEquals(id1.hashCode(), id2.hashCode());
    }

    @Test
    void testHashCodeDifferentOrderId() {
        OrderPurchasableId id1 = new OrderPurchasableId(1L, 10L);
        OrderPurchasableId id2 = new OrderPurchasableId(2L, 10L);
        assertNotEquals(id1.hashCode(), id2.hashCode());
    }

    @Test
    void testHashCodeDifferentPurchasableId() {
        OrderPurchasableId id1 = new OrderPurchasableId(1L, 10L);
        OrderPurchasableId id2 = new OrderPurchasableId(1L, 20L);
        assertNotEquals(id1.hashCode(), id2.hashCode());
    }
}
