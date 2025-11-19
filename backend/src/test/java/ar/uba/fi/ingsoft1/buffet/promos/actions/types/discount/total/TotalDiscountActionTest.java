package ar.uba.fi.ingsoft1.buffet.promos.actions.types.discount.total;

import ar.uba.fi.ingsoft1.buffet.promos.preview.OrderPreview;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;


public class TotalDiscountActionTest {

    private static final String PERCENTAGE = "PERCENTAGE";
    private static final Integer PERCENTAGE_VALUE = 10;

    private static final String FIXED = "FIXED";
    private static final Integer FIXED_VALUE = 100;

    private static final Float TOTAL = 1000F;

    @Mock
    private OrderPreview orderPreview;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testApplyPercentageDiscountReducesTotalCorrectly() {
        TotalDiscountActionDTO dto = mock(TotalDiscountActionDTO.class);
        when(dto.getDiscountType()).thenReturn(PERCENTAGE);
        when(dto.getDiscountValue()).thenReturn(PERCENTAGE_VALUE);

        TotalDiscountAction action = new TotalDiscountAction(dto);

        when(orderPreview.getTotal()).thenReturn(TOTAL);

        action.apply(orderPreview);

        ArgumentCaptor<Float> captor = ArgumentCaptor.forClass(Float.class);
        verify(orderPreview).setTotal(captor.capture());

        assertEquals(TOTAL - (PERCENTAGE_VALUE / 100F) * TOTAL, captor.getValue());
    }

    @Test
    public void testApplyFixedDiscountReducesTotalCorrectly() {
        TotalDiscountActionDTO dto = mock(TotalDiscountActionDTO.class);
        when(dto.getDiscountType()).thenReturn(FIXED);
        when(dto.getDiscountValue()).thenReturn(FIXED_VALUE);

        TotalDiscountAction action = new TotalDiscountAction(dto);

        when(orderPreview.getTotal()).thenReturn(TOTAL);

        action.apply(orderPreview);

        ArgumentCaptor<Float> captor = ArgumentCaptor.forClass(Float.class);
        verify(orderPreview).setTotal(captor.capture());

        assertEquals(TOTAL - FIXED_VALUE, captor.getValue());
    }

    @Test
    public void testApplyFixedDiscountDoesNotGoBelowZero() {
        TotalDiscountActionDTO dto = mock(TotalDiscountActionDTO.class);
        when(dto.getDiscountType()).thenReturn(FIXED);
        when(dto.getDiscountValue()).thenReturn(11 * FIXED_VALUE);

        TotalDiscountAction action = new TotalDiscountAction(dto);

        when(orderPreview.getTotal()).thenReturn(TOTAL);

        action.apply(orderPreview);

        ArgumentCaptor<Float> captor = ArgumentCaptor.forClass(Float.class);
        verify(orderPreview).setTotal(captor.capture());

        assertEquals(0F, captor.getValue());
    }
}
