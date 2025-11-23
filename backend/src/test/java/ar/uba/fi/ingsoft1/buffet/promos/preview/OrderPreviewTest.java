package ar.uba.fi.ingsoft1.buffet.promos.preview;

import ar.uba.fi.ingsoft1.buffet.orders.dtos.OrderCreateDTO;
import ar.uba.fi.ingsoft1.buffet.promos.enums.PaymentMethod;
import ar.uba.fi.ingsoft1.buffet.purchasables.dtos.PurchasableDTO;
import ar.uba.fi.ingsoft1.buffet.stock.PurchasableItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springdoc.api.OpenApiResourceNotFoundException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;


public class OrderPreviewTest {

    private static final Long ID = 1L;
    private static final String NAME = "burger";
    private static final String DESCRIPTION = "a delicious burger";
    private static final String CATEGORY = "burgers";
    private static final Float PRICE = 1000F;
    private static final String PHOTO_URL = "url";
    private static final Integer AVAILABLE = 10;

    private static final Long NONEXISTENT_ID = 99L;

    private static final Integer AMOUNT = 2;

    private static final String CASH = "CASH";

    private OrderPreview orderPreview;
    private Map<Long, PurchasableDTO> purchasableMap;
    private List<OrderPreviewItem> items;

    @BeforeEach
    public void setup() {
        purchasableMap = new HashMap<>();
        items = new ArrayList<>();

        OrderCreateDTO orderDTO = new OrderCreateDTO(new ArrayList<>(), 0F, CASH);
        orderPreview = new OrderPreview(orderDTO, purchasableMap, items);
        assertEquals(0F, orderPreview.getOriginalTotal());
    }

    @Test
    public void testGetPurchasablePriceByIdReturnsPriceWhenExists() {
        purchasableMap.put(ID, new PurchasableDTO(ID, NAME, DESCRIPTION, CATEGORY, PRICE, PHOTO_URL, AVAILABLE));
        assertEquals(PRICE, orderPreview.getPurchasablePriceById(ID));
    }

    @Test
    public void testGetPurchasablePriceByIdThrowsExceptionWhenNotFound() {
        assertThrows(OpenApiResourceNotFoundException.class, () -> orderPreview.getPurchasablePriceById(NONEXISTENT_ID));
    }

    @Test
    public void testAddPurchasableByIdNewItemAddsItemAndUpdatesTotal() {
        purchasableMap.put(ID, new PurchasableDTO(ID, NAME, DESCRIPTION, CATEGORY, PRICE, PHOTO_URL, AVAILABLE));

        orderPreview.addPurchasableById(ID, PRICE, AMOUNT);

        assertEquals(1, orderPreview.getItems().size());
        assertEquals(AMOUNT, orderPreview.getItems().getFirst().getAmount());
        assertEquals(PRICE * AMOUNT, orderPreview.getTotal());
    }

    @Test
    public void testAddPurchasableByIdUpdatesAmountAndPriceWhenExists() {
        purchasableMap.put(ID, new PurchasableDTO(ID, NAME, DESCRIPTION, CATEGORY, PRICE, PHOTO_URL, AVAILABLE));

        PurchasableItem existingItem = new PurchasableItem(ID, NAME, AMOUNT);
        items.add(new OrderPreviewItem(existingItem, PRICE));
        orderPreview.setTotal(PRICE);

        orderPreview.addPurchasableById(ID, PRICE, AMOUNT);

        assertEquals(1, orderPreview.getItems().size());
        OrderPreviewItem item = orderPreview.getItems().getFirst();

        assertEquals(2 * AMOUNT, item.getAmount());
        assertEquals(PRICE + AMOUNT * PRICE, item.getTotalPrice());
        assertEquals(PRICE + AMOUNT * PRICE, orderPreview.getTotal());
    }

    @Test
    public void testAddPurchasableByIdDoesNothingWhenNotEnoughStock() {
        purchasableMap.put(ID, new PurchasableDTO(ID, NAME, DESCRIPTION, CATEGORY, PRICE, PHOTO_URL, 1));

        orderPreview.addPurchasableById(ID, PRICE, AMOUNT);

        assertTrue(orderPreview.getItems().isEmpty());
        assertEquals(0f, orderPreview.getTotal());
    }

    @Test
    public void testToOrderCreateDTO() {
        PurchasableItem stockItem = new PurchasableItem(ID, NAME, AMOUNT);
        OrderPreviewItem item = new OrderPreviewItem(stockItem, PRICE);

        OrderCreateDTO orderDTO = new OrderCreateDTO(new ArrayList<>(), 0F, CASH);
        OrderPreview preview = new OrderPreview(orderDTO, new HashMap<>(), List.of(item));

        preview.setTotal(PRICE * AMOUNT);
        preview.setPaymentMethod(PaymentMethod.CASH);

        OrderCreateDTO resultDTO = preview.toOrderDTO();

        assertEquals(PRICE * AMOUNT, resultDTO.total());
        assertEquals(CASH, resultDTO.paymentMethod());
        assertEquals(1, resultDTO.purchasables().size());
        PurchasableItem resultItem = resultDTO.purchasables().getFirst();

        assertEquals(ID, resultItem.id());
        assertEquals(NAME, resultItem.name());
        assertEquals(AMOUNT, resultItem.amount());
    }
}
