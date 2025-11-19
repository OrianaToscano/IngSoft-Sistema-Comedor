package ar.uba.fi.ingsoft1.buffet.promos.actions.types.add.purchasable;

import ar.uba.fi.ingsoft1.buffet.promos.actions.Action;
import ar.uba.fi.ingsoft1.buffet.promos.preview.OrderPreview;
import ar.uba.fi.ingsoft1.buffet.promos.preview.OrderPreviewItem;
import ar.uba.fi.ingsoft1.buffet.purchasables.dtos.PurchasableDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.mockito.Mockito.*;

public class AddPurchasableActionTest {
    private static final Integer AMOUNT = 2;

    private static final String PERCENTAGE = "PERCENTAGE";
    private static final Integer PERCENTAGE_VALUE = 10;

    private static final String FIXED = "FIXED";
    private static final Integer FIXED_VALUE = 100;

    private static final Float DRINK_PRICE = 1000F;
    private static final Float BURGER_PRICE = 1500F;


    private static final Long DRINK_ID = 1L;
    private static final Long BURGER_ID = 2L;

    @Mock
    private OrderPreview orderPreview;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
        when(orderPreview.getPurchasablePriceById(DRINK_ID)).thenReturn(DRINK_PRICE);
        when(orderPreview.getPurchasablePriceById(BURGER_ID)).thenReturn(BURGER_PRICE);
    }

    @Test
    public void testPercentageDiscountAppliedWhenDiscountTypeIsPercentage() {
        AddPurchasableActionDTO dto = mock(AddPurchasableActionDTO.class);
        when(dto.getPurchasableId()).thenReturn(DRINK_ID);
        when(dto.getDiscountType()).thenReturn(PERCENTAGE);
        when(dto.getDiscountValue()).thenReturn(PERCENTAGE_VALUE);
        when(dto.getAmount()).thenReturn(AMOUNT);

        AddPurchasableAction action = new AddPurchasableAction(dto);

        action.apply(orderPreview);

        float newPrice = DRINK_PRICE - (DRINK_PRICE / 100) * PERCENTAGE_VALUE;

        verify(orderPreview, times(1)).addPurchasableById(DRINK_ID, newPrice, AMOUNT);
        verify(orderPreview, times(2)).getPurchasablePriceById(DRINK_ID);
    }

    @Test
    public void testPercentageDiscountAppliedWhenDiscountTypeIsFixed() {
        AddPurchasableActionDTO dto = mock(AddPurchasableActionDTO.class);
        when(dto.getPurchasableId()).thenReturn(DRINK_ID);
        when(dto.getDiscountType()).thenReturn(FIXED);
        when(dto.getDiscountValue()).thenReturn(FIXED_VALUE);
        when(dto.getAmount()).thenReturn(AMOUNT);

        AddPurchasableAction action = new AddPurchasableAction(dto);

        action.apply(orderPreview);

        float newPrice = (DRINK_PRICE * AMOUNT - FIXED_VALUE) / AMOUNT;

        verify(orderPreview, times(1)).addPurchasableById(DRINK_ID, newPrice, AMOUNT);
        verify(orderPreview, times(2)).getPurchasablePriceById(DRINK_ID);
    }
}