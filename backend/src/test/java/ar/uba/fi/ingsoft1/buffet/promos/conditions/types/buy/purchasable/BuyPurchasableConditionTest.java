package ar.uba.fi.ingsoft1.buffet.promos.conditions.types.buy.purchasable;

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

public class BuyPurchasableConditionTest {

    private static final String AT_LEAST = "AT_LEAST";
    private static final String EXACTLY = "EXACTLY";
    private static final String AT_MOST = "AT_MOST";
    private static final Integer AMOUNT = 2;
    private static final Float SPENDS = 1000F;

    private static final Long DRINK_ID = 1L;
    private static final Long BURGER_ID = 2L;

    @Mock
    private OrderPreview orderPreview;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testEvaluateReturnsTrueWhenAtLeastAmountMatches() {
        BuyPurchasableConditionDTO  dto = mock(BuyPurchasableConditionDTO.class);
        when(dto.getPurchasableId()).thenReturn(DRINK_ID);
        when(dto.getOperator()).thenReturn(AT_LEAST);
        when(dto.getAmount()).thenReturn(AMOUNT - 1);
        when(dto.getSpends()).thenReturn(null);

        BuyPurchasableCondition condition = new BuyPurchasableCondition (dto);

        OrderPreviewItem item = mock(OrderPreviewItem.class);
        when(item.getId()).thenReturn(DRINK_ID);
        when(item.getAmount()).thenReturn(AMOUNT);

        PurchasableDTO product = mock(PurchasableDTO.class);
        when(product.id()).thenReturn(DRINK_ID);
        when(orderPreview.getPurchasableById(DRINK_ID)).thenReturn(product);

        when(orderPreview.getItems()).thenReturn(List.of(item));

        assertTrue(condition.evaluate(orderPreview));
    }

    @Test
    public void testEvaluateReturnsFalseWhenAtLeastAmountDoesNotMatch() {
        BuyPurchasableConditionDTO dto = mock(BuyPurchasableConditionDTO.class);
        when(dto.getPurchasableId()).thenReturn(DRINK_ID);
        when(dto.getOperator()).thenReturn(AT_LEAST);
        when(dto.getAmount()).thenReturn(AMOUNT);
        when(dto.getSpends()).thenReturn(null);

        BuyPurchasableCondition condition = new BuyPurchasableCondition(dto);

        OrderPreviewItem item = mock(OrderPreviewItem.class);
        when(item.getId()).thenReturn(DRINK_ID);
        when(item.getAmount()).thenReturn(AMOUNT);

        PurchasableDTO product = mock(PurchasableDTO.class);
        when(product.id()).thenReturn(DRINK_ID);
        when(orderPreview.getPurchasableById(DRINK_ID)).thenReturn(product);

        when(orderPreview.getItems()).thenReturn(List.of(item));

        assertTrue(condition.evaluate(orderPreview));
    }

    @Test
    public void testEvaluateReturnsTrueWhenExactlyAmountMatches() {
        BuyPurchasableConditionDTO dto = mock(BuyPurchasableConditionDTO.class);
        when(dto.getPurchasableId()).thenReturn(DRINK_ID);
        when(dto.getOperator()).thenReturn(EXACTLY);
        when(dto.getAmount()).thenReturn(AMOUNT);
        when(dto.getSpends()).thenReturn(null);

        BuyPurchasableCondition condition = new BuyPurchasableCondition(dto);

        OrderPreviewItem item = mock(OrderPreviewItem.class);
        when(item.getId()).thenReturn(DRINK_ID);
        when(item.getAmount()).thenReturn(AMOUNT);

        PurchasableDTO product = mock(PurchasableDTO.class);
        when(product.id()).thenReturn(DRINK_ID);
        when(orderPreview.getPurchasableById(DRINK_ID)).thenReturn(product);

        when(orderPreview.getItems()).thenReturn(List.of(item));

        assertTrue(condition.evaluate(orderPreview));
    }

    @Test
    public void testEvaluateReturnsFalseWhenExactlyAmountDoesNotMatch() {
        BuyPurchasableConditionDTO dto = mock(BuyPurchasableConditionDTO.class);
        when(dto.getPurchasableId()).thenReturn(DRINK_ID);
        when(dto.getOperator()).thenReturn(EXACTLY);
        when(dto.getAmount()).thenReturn(AMOUNT + 1);
        when(dto.getSpends()).thenReturn(null);

        BuyPurchasableCondition condition = new BuyPurchasableCondition(dto);

        OrderPreviewItem item = mock(OrderPreviewItem.class);
        when(item.getId()).thenReturn(DRINK_ID);
        when(item.getAmount()).thenReturn(AMOUNT);

        PurchasableDTO product = mock(PurchasableDTO.class);
        when(product.id()).thenReturn(DRINK_ID);
        when(orderPreview.getPurchasableById(DRINK_ID)).thenReturn(product);

        when(orderPreview.getItems()).thenReturn(List.of(item));

        assertFalse(condition.evaluate(orderPreview));
    }

    @Test
    public void testEvaluateReturnsTrueWhenAtMostAmountMatches() {
        BuyPurchasableConditionDTO dto = mock(BuyPurchasableConditionDTO.class);
        when(dto.getPurchasableId()).thenReturn(DRINK_ID);
        when(dto.getOperator()).thenReturn(AT_MOST);
        when(dto.getAmount()).thenReturn(AMOUNT);
        when(dto.getSpends()).thenReturn(null);

        BuyPurchasableCondition condition = new BuyPurchasableCondition(dto);

        OrderPreviewItem item = mock(OrderPreviewItem.class);
        when(item.getId()).thenReturn(DRINK_ID);
        when(item.getAmount()).thenReturn(AMOUNT);

        PurchasableDTO product = mock(PurchasableDTO.class);
        when(product.id()).thenReturn(DRINK_ID);
        when(orderPreview.getPurchasableById(DRINK_ID)).thenReturn(product);

        when(orderPreview.getItems()).thenReturn(List.of(item));

        assertTrue(condition.evaluate(orderPreview));
    }

    @Test
    public void testEvaluateReturnsFalseWhenAtMostAmountDoesNotMatch() {
        BuyPurchasableConditionDTO dto = mock(BuyPurchasableConditionDTO.class);
        when(dto.getPurchasableId()).thenReturn(DRINK_ID);
        when(dto.getOperator()).thenReturn(AT_MOST);
        when(dto.getAmount()).thenReturn(AMOUNT - 1);
        when(dto.getSpends()).thenReturn(null);

        BuyPurchasableCondition condition = new BuyPurchasableCondition(dto);

        OrderPreviewItem item = mock(OrderPreviewItem.class);
        when(item.getId()).thenReturn(DRINK_ID);
        when(item.getAmount()).thenReturn(AMOUNT);

        PurchasableDTO product = mock(PurchasableDTO.class);
        when(product.id()).thenReturn(DRINK_ID);
        when(orderPreview.getPurchasableById(DRINK_ID)).thenReturn(product);

        when(orderPreview.getItems()).thenReturn(List.of(item));

        assertFalse(condition.evaluate(orderPreview));
    }

    @Test
    public void testEvaluateReturnsTrueWhenAtLeastSpendsMatches() {
        BuyPurchasableConditionDTO dto = mock(BuyPurchasableConditionDTO.class);
        when(dto.getPurchasableId()).thenReturn(DRINK_ID);
        when(dto.getOperator()).thenReturn(AT_LEAST);
        when(dto.getAmount()).thenReturn(null);
        when(dto.getSpends()).thenReturn(SPENDS);

        BuyPurchasableCondition condition = new BuyPurchasableCondition(dto);

        OrderPreviewItem item = mock(OrderPreviewItem.class);
        when(item.getId()).thenReturn(DRINK_ID);
        when(item.getTotalPrice()).thenReturn(2 * SPENDS);

        PurchasableDTO product = mock(PurchasableDTO.class);
        when(product.id()).thenReturn(DRINK_ID);
        when(orderPreview.getPurchasableById(DRINK_ID)).thenReturn(product);

        when(orderPreview.getItems()).thenReturn(List.of(item));

        assertTrue(condition.evaluate(orderPreview));
    }

    @Test
    public void testEvaluateReturnsFalseWhenAtLeastSpendsDoesNotMatch() {
        BuyPurchasableConditionDTO dto = mock(BuyPurchasableConditionDTO.class);
        when(dto.getPurchasableId()).thenReturn(DRINK_ID);
        when(dto.getOperator()).thenReturn(AT_LEAST);
        when(dto.getAmount()).thenReturn(null);
        when(dto.getSpends()).thenReturn(SPENDS);

        BuyPurchasableCondition condition = new BuyPurchasableCondition(dto);

        OrderPreviewItem item = mock(OrderPreviewItem.class);
        when(item.getId()).thenReturn(DRINK_ID);
        when(item.getTotalPrice()).thenReturn(0.5F * SPENDS);

        PurchasableDTO product = mock(PurchasableDTO.class);
        when(product.id()).thenReturn(DRINK_ID);
        when(orderPreview.getPurchasableById(DRINK_ID)).thenReturn(product);

        when(orderPreview.getItems()).thenReturn(List.of(item));

        assertFalse(condition.evaluate(orderPreview));
    }

    @Test
    public void testEvaluateReturnsTrueWhenExactlySpendsMatches() {
        BuyPurchasableConditionDTO dto = mock(BuyPurchasableConditionDTO.class);
        when(dto.getPurchasableId()).thenReturn(DRINK_ID);
        when(dto.getOperator()).thenReturn(EXACTLY);
        when(dto.getAmount()).thenReturn(null);
        when(dto.getSpends()).thenReturn(SPENDS);

        BuyPurchasableCondition condition = new BuyPurchasableCondition(dto);

        OrderPreviewItem item = mock(OrderPreviewItem.class);
        when(item.getId()).thenReturn(DRINK_ID);
        when(item.getTotalPrice()).thenReturn(SPENDS);

        PurchasableDTO product = mock(PurchasableDTO.class);
        when(product.id()).thenReturn(DRINK_ID);
        when(orderPreview.getPurchasableById(DRINK_ID)).thenReturn(product);

        when(orderPreview.getItems()).thenReturn(List.of(item));

        assertTrue(condition.evaluate(orderPreview));
    }

    @Test
    public void testEvaluateReturnsFalseWhenExactlySpendsDoesNotMatch() {
        BuyPurchasableConditionDTO dto = mock(BuyPurchasableConditionDTO.class);
        when(dto.getPurchasableId()).thenReturn(DRINK_ID);
        when(dto.getOperator()).thenReturn(EXACTLY);
        when(dto.getAmount()).thenReturn(null);
        when(dto.getSpends()).thenReturn(SPENDS);

        BuyPurchasableCondition condition = new BuyPurchasableCondition(dto);

        OrderPreviewItem item = mock(OrderPreviewItem.class);
        when(item.getId()).thenReturn(DRINK_ID);
        when(item.getTotalPrice()).thenReturn(2 * SPENDS);

        PurchasableDTO product = mock(PurchasableDTO.class);
        when(product.id()).thenReturn(DRINK_ID);
        when(orderPreview.getPurchasableById(DRINK_ID)).thenReturn(product);

        when(orderPreview.getItems()).thenReturn(List.of(item));

        assertFalse(condition.evaluate(orderPreview));
    }

    @Test
    public void testEvaluateReturnsTrueWhenAtMostSpendsMatches() {
        BuyPurchasableConditionDTO dto = mock(BuyPurchasableConditionDTO.class);
        when(dto.getPurchasableId()).thenReturn(DRINK_ID);
        when(dto.getOperator()).thenReturn(AT_MOST);
        when(dto.getAmount()).thenReturn(null);
        when(dto.getSpends()).thenReturn(SPENDS);

        BuyPurchasableCondition condition = new BuyPurchasableCondition(dto);

        OrderPreviewItem item = mock(OrderPreviewItem.class);
        when(item.getId()).thenReturn(DRINK_ID);
        when(item.getTotalPrice()).thenReturn(0.5F * SPENDS);

        PurchasableDTO product = mock(PurchasableDTO.class);
        when(product.id()).thenReturn(DRINK_ID);
        when(orderPreview.getPurchasableById(DRINK_ID)).thenReturn(product);

        when(orderPreview.getItems()).thenReturn(List.of(item));

        assertTrue(condition.evaluate(orderPreview));
    }

    @Test
    public void testEvaluateReturnsFalseWhenAtMostSpendsDoesNotMatch() {
        BuyPurchasableConditionDTO dto = mock(BuyPurchasableConditionDTO.class);
        when(dto.getPurchasableId()).thenReturn(DRINK_ID);
        when(dto.getOperator()).thenReturn(AT_MOST);
        when(dto.getAmount()).thenReturn(null);
        when(dto.getSpends()).thenReturn(SPENDS);

        BuyPurchasableCondition condition = new BuyPurchasableCondition(dto);

        OrderPreviewItem item = mock(OrderPreviewItem.class);
        when(item.getId()).thenReturn(DRINK_ID);
        when(item.getTotalPrice()).thenReturn(2 * SPENDS);

        PurchasableDTO product = mock(PurchasableDTO.class);
        when(product.id()).thenReturn(DRINK_ID);
        when(orderPreview.getPurchasableById(DRINK_ID)).thenReturn(product);

        when(orderPreview.getItems()).thenReturn(List.of(item));

        assertFalse(condition.evaluate(orderPreview));
    }

    @Test
    public void testEvaluateReturnsFalseWhenIdDoesNotMatch() {
        BuyPurchasableConditionDTO dto = mock(BuyPurchasableConditionDTO.class);
        when(dto.getPurchasableId()).thenReturn(DRINK_ID);
        when(dto.getOperator()).thenReturn(EXACTLY);
        when(dto.getAmount()).thenReturn(AMOUNT);
        when(dto.getSpends()).thenReturn(null);

        BuyPurchasableCondition condition = new BuyPurchasableCondition(dto);

        OrderPreviewItem item = mock(OrderPreviewItem.class);
        when(item.getId()).thenReturn(BURGER_ID);
        when(item.getAmount()).thenReturn(AMOUNT);

        PurchasableDTO product = mock(PurchasableDTO.class);
        when(product.id()).thenReturn(BURGER_ID);
        when(orderPreview.getPurchasableById(BURGER_ID)).thenReturn(product);

        when(orderPreview.getItems()).thenReturn(List.of(item));

        assertFalse(condition.evaluate(orderPreview));
    }
}
