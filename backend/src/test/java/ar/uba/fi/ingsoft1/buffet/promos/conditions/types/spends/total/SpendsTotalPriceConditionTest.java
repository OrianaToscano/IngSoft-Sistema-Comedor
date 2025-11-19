package ar.uba.fi.ingsoft1.buffet.promos.conditions.types.spends.total;

import ar.uba.fi.ingsoft1.buffet.promos.preview.OrderPreview;
import ar.uba.fi.ingsoft1.buffet.promos.preview.OrderPreviewItem;
import ar.uba.fi.ingsoft1.buffet.purchasables.dtos.PurchasableDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class SpendsTotalPriceConditionTest {

    private static final String AT_LEAST = "AT_LEAST";
    private static final String EXACTLY = "EXACTLY";
    private static final String AT_MOST = "AT_MOST";
    private static final Float SPENDS = 1000F;

    @Mock
    private OrderPreview orderPreview;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testEvaluateReturnsTrueWhenAtLeastSpendsMatches() {
        SpendsTotalPriceConditionDTO dto = mock(SpendsTotalPriceConditionDTO.class);
        when(dto.getOperator()).thenReturn(AT_LEAST);
        when(dto.getSpends()).thenReturn(SPENDS);

        SpendsTotalPriceCondition condition = new SpendsTotalPriceCondition(dto);

        when(orderPreview.getTotal()).thenReturn(2 * SPENDS);

        assertTrue(condition.evaluate(orderPreview));
    }

    @Test
    public void testEvaluateReturnsFalseWhenAtLeastSpendsDoesNotMatch() {
        SpendsTotalPriceConditionDTO dto = mock(SpendsTotalPriceConditionDTO.class);
        when(dto.getOperator()).thenReturn(AT_LEAST);
        when(dto.getSpends()).thenReturn(SPENDS);

        SpendsTotalPriceCondition condition = new SpendsTotalPriceCondition(dto);

        when(orderPreview.getTotal()).thenReturn(0.5F * SPENDS);


        assertFalse(condition.evaluate(orderPreview));
    }

    @Test
    public void testEvaluateReturnsTrueWhenExactlySpendsMatches() {
        SpendsTotalPriceConditionDTO dto = mock(SpendsTotalPriceConditionDTO.class);
        when(dto.getOperator()).thenReturn(EXACTLY);
        when(dto.getSpends()).thenReturn(SPENDS);

        SpendsTotalPriceCondition condition = new SpendsTotalPriceCondition(dto);

        when(orderPreview.getTotal()).thenReturn(SPENDS);

        assertTrue(condition.evaluate(orderPreview));
    }

    @Test
    public void testEvaluateReturnsFalseWhenExactlySpendsDoesNotMatch() {
        SpendsTotalPriceConditionDTO dto = mock(SpendsTotalPriceConditionDTO.class);
        when(dto.getOperator()).thenReturn(EXACTLY);
        when(dto.getSpends()).thenReturn(SPENDS);

        SpendsTotalPriceCondition condition = new SpendsTotalPriceCondition(dto);

        when(orderPreview.getTotal()).thenReturn(2F * SPENDS);

        assertFalse(condition.evaluate(orderPreview));
    }

    @Test
    public void testEvaluateReturnsTrueWhenAtMostSpendsMatches() {
        SpendsTotalPriceConditionDTO dto = mock(SpendsTotalPriceConditionDTO.class);
        when(dto.getOperator()).thenReturn(AT_MOST);
        when(dto.getSpends()).thenReturn(SPENDS);

        SpendsTotalPriceCondition condition = new SpendsTotalPriceCondition(dto);

        when(orderPreview.getTotal()).thenReturn(0.5F * SPENDS);

        assertTrue(condition.evaluate(orderPreview));
    }

    @Test
    public void testEvaluateReturnsFalseWhenAtMostSpendsDoesNotMatch() {
        SpendsTotalPriceConditionDTO dto = mock(SpendsTotalPriceConditionDTO.class);
        when(dto.getOperator()).thenReturn(AT_MOST);
        when(dto.getSpends()).thenReturn(SPENDS);

        SpendsTotalPriceCondition condition = new SpendsTotalPriceCondition(dto);

        when(orderPreview.getTotal()).thenReturn(2 * SPENDS);

        assertFalse(condition.evaluate(orderPreview));
    }
}
