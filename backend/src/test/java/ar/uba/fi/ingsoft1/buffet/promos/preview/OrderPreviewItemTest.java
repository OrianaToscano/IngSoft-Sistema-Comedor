package ar.uba.fi.ingsoft1.buffet.promos.preview;

import ar.uba.fi.ingsoft1.buffet.stock.PurchasableItem;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;


public class OrderPreviewItemTest {

    private static final Long ID = 1L;
    private static final String NAME = "burger";
    private static final Integer AMOUNT = 2;

    private static final Float PRICE = 1000F;

    @Test
    public void testConstructorAndGetters() {
        PurchasableItem stockItem = new PurchasableItem(ID, NAME, AMOUNT);
        OrderPreviewItem item = new OrderPreviewItem(stockItem, PRICE);

        assertEquals(ID, item.getId());
        assertEquals(NAME, item.getName());
        assertEquals(AMOUNT, item.getAmount());
        assertEquals(PRICE, item.getTotalPrice());
        assertEquals(0, item.getOriginalAmount());
    }

    @Test
    public void testSetAmountUpdatesAmount() {
        PurchasableItem stockItem = new PurchasableItem(ID, NAME, AMOUNT);
        OrderPreviewItem item = new OrderPreviewItem(stockItem, PRICE);

        item.setAmount(AMOUNT + 1);

        assertEquals(AMOUNT + 1, item.getAmount());
    }

    @Test
    public void testSetPriceUpdatesPrice() {
        PurchasableItem stockItem = new PurchasableItem(ID, NAME, AMOUNT);
        OrderPreviewItem item = new OrderPreviewItem(stockItem, PRICE);

        item.setPrice(2 * PRICE);

        assertEquals(2 * PRICE, item.getTotalPrice());
    }

    @Test
    public void testSetOriginalAmountUpdatesOriginalAmount() {
        PurchasableItem stockItem = new PurchasableItem(ID, NAME, AMOUNT);
        OrderPreviewItem item = new OrderPreviewItem(stockItem, PRICE);

        item.setOriginalAmount(AMOUNT);

        assertEquals(AMOUNT, item.getOriginalAmount());
    }

    @Test
    public void testToPurchasableItem() {
        PurchasableItem stockItem = new PurchasableItem(ID, NAME, AMOUNT);
        OrderPreviewItem item = new OrderPreviewItem(stockItem, PRICE);

        item.setAmount(AMOUNT + 1);

        PurchasableItem result = item.toPurchasableItem();

        assertEquals(ID, result.id());
        assertEquals(NAME, result.name());
        assertEquals(AMOUNT + 1, result.amount());
    }
}
