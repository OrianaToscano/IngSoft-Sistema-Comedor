package ar.uba.fi.ingsoft1.buffet.promos.actions.types.discount.purchasable;

import ar.uba.fi.ingsoft1.buffet.promos.preview.OrderPreview;
import ar.uba.fi.ingsoft1.buffet.promos.preview.OrderPreviewItem;
import ar.uba.fi.ingsoft1.buffet.purchasables.dtos.PurchasableDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;


public class PurchasableDiscountActionTest {

    private static final Long DRINK_ID = 1L;
    private static final String DRINKS_CATEGORY = "drinks";

    private static final Long BURGER_ID = 2L;
    private static final String BURGERS_CATEGORY = "burgers";

    private static final String PERCENTAGE = "PERCENTAGE";
    private static final Integer PERCENTAGE_VALUE = 10;

    private static final String FIXED = "FIXED";
    private static final Integer FIXED_VALUE = 100;

    private static final Integer AMOUNT = 2;
    private static final Float TOTAL = 1000F;

    @Mock
    private OrderPreview orderPreview;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    private PurchasableDiscountAction createAction(Long id, Integer amount, String type, Integer value) {
        PurchasableDiscountActionDTO dto = mock(PurchasableDiscountActionDTO.class);
        when(dto.getPurchasableId()).thenReturn(id);
        when(dto.getAmount()).thenReturn(amount);
        when(dto.getDiscountType()).thenReturn(type);
        when(dto.getDiscountValue()).thenReturn(value);

        return new PurchasableDiscountAction(dto);
    }

    private OrderPreviewItem mockItem(Long id, String category, Float price, Integer amount) {
        OrderPreviewItem item = mock(OrderPreviewItem.class);
        when(item.getId()).thenReturn(id);
        when(item.getAmount()).thenReturn(amount);
        when(item.getTotalPrice()).thenReturn(price * amount);

        PurchasableDTO dto = mock(PurchasableDTO.class);
        when(dto.category()).thenReturn(category);
        when(dto.price()).thenReturn(price);

        when(orderPreview.getPurchasableById(id)).thenReturn(dto);
        lenient().when(orderPreview.getPurchasablePriceById(id)).thenReturn(price);

        return item;
    }

    @Test
    public void testApplyPercentageAppliesDiscountCorrectlyWhenPurchasableMatches() {
        PurchasableDiscountAction action = createAction(DRINK_ID, AMOUNT, PERCENTAGE, PERCENTAGE_VALUE);

        float price = TOTAL / AMOUNT;
        OrderPreviewItem item = mockItem(DRINK_ID, DRINKS_CATEGORY, price, AMOUNT);

        when(orderPreview.getItems()).thenReturn(List.of(item));

        action.apply(orderPreview);

        ArgumentCaptor<Float> captor = ArgumentCaptor.forClass(Float.class);
        verify(item).setPrice(captor.capture());

        float expected = AMOUNT * (price - (PERCENTAGE_VALUE / 100F) * price);
        assertEquals(expected, captor.getValue());
    }

    @Test
    public void testApplyPercentageDoesNotApplyDiscountWhenPurchasableDoesNotMatch() {
        PurchasableDiscountAction action = createAction(DRINK_ID, AMOUNT, PERCENTAGE, PERCENTAGE_VALUE);

        float price = TOTAL / AMOUNT;
        OrderPreviewItem item = mockItem(BURGER_ID, BURGERS_CATEGORY, price, AMOUNT);

        when(orderPreview.getItems()).thenReturn(List.of(item));

        action.apply(orderPreview);

        verify(item, never()).setPrice(anyFloat());
    }

    @Test
    public void testApplyFixedLimitedAmountAppliesDiscountCorrectly() {
        PurchasableDiscountAction action = createAction(BURGER_ID, 1, FIXED, FIXED_VALUE);

        float price = TOTAL / AMOUNT;
        OrderPreviewItem item = mockItem(BURGER_ID, BURGERS_CATEGORY, price, AMOUNT);

        when(orderPreview.getItems()).thenReturn(List.of(item));
        when(orderPreview.getTotal()).thenReturn(TOTAL);

        action.apply(orderPreview);

        verify(item).setPrice(TOTAL - FIXED_VALUE);
    }

    @Test
    public void testApplyFixedDoesNotApplyDiscountWhenPurchasableDoesNotMatch() {
        PurchasableDiscountAction action = createAction(DRINK_ID, AMOUNT, PERCENTAGE, PERCENTAGE_VALUE);

        float price = TOTAL / AMOUNT;
        OrderPreviewItem item = mockItem(BURGER_ID, BURGERS_CATEGORY, price, AMOUNT);

        when(orderPreview.getItems()).thenReturn(List.of(item));

        action.apply(orderPreview);

        verify(item, never()).setPrice(anyFloat());
    }

    @Test
    public void testApplyPartialDiscountWhenLimitedQuantity() {
        PurchasableDiscountAction action = createAction(DRINK_ID, AMOUNT, PERCENTAGE, PERCENTAGE_VALUE);

        float price = TOTAL;
        OrderPreviewItem item = mockItem(DRINK_ID, DRINKS_CATEGORY, price, AMOUNT + 1);

        when(orderPreview.getItems()).thenReturn(List.of(item));
        float total = (AMOUNT + 1) * price;
        when(orderPreview.getTotal()).thenReturn(total);

        action.apply(orderPreview);

        float expected = total - (AMOUNT * price * (PERCENTAGE_VALUE / 100F));
        verify(item).setPrice(expected);
    }
}
