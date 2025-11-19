package ar.uba.fi.ingsoft1.buffet.promos.conditions.types.buy.category;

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


public class BuyCategoryConditionTest {

    private static final String DRINKS_CATEGORY = "drinks";
    private static final String BURGERS_CATEGORY = "burgers";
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
        BuyCategoryConditionDTO dto = mock(BuyCategoryConditionDTO.class);
        when(dto.getCategory()).thenReturn(DRINKS_CATEGORY);
        when(dto.getOperator()).thenReturn(AT_LEAST);
        when(dto.getAmount()).thenReturn(AMOUNT - 1);
        when(dto.getSpends()).thenReturn(null);

        BuyCategoryCondition condition = new BuyCategoryCondition(dto);

        OrderPreviewItem item = mock(OrderPreviewItem.class);
        when(item.getId()).thenReturn(DRINK_ID);
        when(item.getAmount()).thenReturn(AMOUNT);

        PurchasableDTO product = mock(PurchasableDTO.class);
        when(product.category()).thenReturn(DRINKS_CATEGORY);
        when(orderPreview.getPurchasableById(DRINK_ID)).thenReturn(product);

        when(orderPreview.getItems()).thenReturn(List.of(item));

        assertTrue(condition.evaluate(orderPreview));
    }

    @Test
    public void testEvaluateReturnsFalseWhenAtLeastAmountDoesNotMatch() {
        BuyCategoryConditionDTO dto = mock(BuyCategoryConditionDTO.class);
        when(dto.getCategory()).thenReturn(DRINKS_CATEGORY);
        when(dto.getOperator()).thenReturn(AT_LEAST);
        when(dto.getAmount()).thenReturn(AMOUNT);
        when(dto.getSpends()).thenReturn(null);

        BuyCategoryCondition condition = new BuyCategoryCondition(dto);

        OrderPreviewItem item = mock(OrderPreviewItem.class);
        when(item.getId()).thenReturn(DRINK_ID);
        when(item.getAmount()).thenReturn(AMOUNT);

        PurchasableDTO product = mock(PurchasableDTO.class);
        when(product.category()).thenReturn(DRINKS_CATEGORY);
        when(orderPreview.getPurchasableById(DRINK_ID)).thenReturn(product);

        when(orderPreview.getItems()).thenReturn(List.of(item));

        assertFalse(condition.evaluate(orderPreview));
    }

    @Test
    public void testEvaluateReturnsTrueWhenExactlyAmountMatches() {
        BuyCategoryConditionDTO dto = mock(BuyCategoryConditionDTO.class);
        when(dto.getCategory()).thenReturn(DRINKS_CATEGORY);
        when(dto.getOperator()).thenReturn(EXACTLY);
        when(dto.getAmount()).thenReturn(AMOUNT);
        when(dto.getSpends()).thenReturn(null);

        BuyCategoryCondition condition = new BuyCategoryCondition(dto);

        OrderPreviewItem item = mock(OrderPreviewItem.class);
        when(item.getId()).thenReturn(DRINK_ID);
        when(item.getAmount()).thenReturn(AMOUNT);

        PurchasableDTO product = mock(PurchasableDTO.class);
        when(product.category()).thenReturn(DRINKS_CATEGORY);
        when(orderPreview.getPurchasableById(DRINK_ID)).thenReturn(product);

        when(orderPreview.getItems()).thenReturn(List.of(item));

        assertTrue(condition.evaluate(orderPreview));
    }

    @Test
    public void testEvaluateReturnsFalseWhenExactlyAmountDoesNotMatch() {
        BuyCategoryConditionDTO dto = mock(BuyCategoryConditionDTO.class);
        when(dto.getCategory()).thenReturn(DRINKS_CATEGORY);
        when(dto.getOperator()).thenReturn(EXACTLY);
        when(dto.getAmount()).thenReturn(AMOUNT + 1);
        when(dto.getSpends()).thenReturn(null);

        BuyCategoryCondition condition = new BuyCategoryCondition(dto);

        OrderPreviewItem item = mock(OrderPreviewItem.class);
        when(item.getId()).thenReturn(DRINK_ID);
        when(item.getAmount()).thenReturn(AMOUNT);

        PurchasableDTO product = mock(PurchasableDTO.class);
        when(product.category()).thenReturn(DRINKS_CATEGORY);
        when(orderPreview.getPurchasableById(DRINK_ID)).thenReturn(product);

        when(orderPreview.getItems()).thenReturn(List.of(item));

        assertFalse(condition.evaluate(orderPreview));
    }

    @Test
    public void testEvaluateReturnsTrueWhenAtMostAmountMatches() {
        BuyCategoryConditionDTO dto = mock(BuyCategoryConditionDTO.class);
        when(dto.getCategory()).thenReturn(DRINKS_CATEGORY);
        when(dto.getOperator()).thenReturn(AT_MOST);
        when(dto.getAmount()).thenReturn(AMOUNT + 1);
        when(dto.getSpends()).thenReturn(null);

        BuyCategoryCondition condition = new BuyCategoryCondition(dto);

        OrderPreviewItem item = mock(OrderPreviewItem.class);
        when(item.getId()).thenReturn(DRINK_ID);
        when(item.getAmount()).thenReturn(AMOUNT);

        PurchasableDTO product = mock(PurchasableDTO.class);
        when(product.category()).thenReturn(DRINKS_CATEGORY);
        when(orderPreview.getPurchasableById(DRINK_ID)).thenReturn(product);

        when(orderPreview.getItems()).thenReturn(List.of(item));

        assertTrue(condition.evaluate(orderPreview));
    }

    @Test
    public void testEvaluateReturnsFalseWhenAtMostAmountDoesNotMatch() {
        BuyCategoryConditionDTO dto = mock(BuyCategoryConditionDTO.class);
        when(dto.getCategory()).thenReturn(DRINKS_CATEGORY);
        when(dto.getOperator()).thenReturn(AT_MOST);
        when(dto.getAmount()).thenReturn(AMOUNT - 1);
        when(dto.getSpends()).thenReturn(null);

        BuyCategoryCondition condition = new BuyCategoryCondition(dto);

        OrderPreviewItem item = mock(OrderPreviewItem.class);
        when(item.getId()).thenReturn(DRINK_ID);
        when(item.getAmount()).thenReturn(AMOUNT);

        PurchasableDTO product = mock(PurchasableDTO.class);
        when(product.category()).thenReturn(DRINKS_CATEGORY);
        when(orderPreview.getPurchasableById(DRINK_ID)).thenReturn(product);

        when(orderPreview.getItems()).thenReturn(List.of(item));

        assertFalse(condition.evaluate(orderPreview));
    }

    @Test
    public void testEvaluateReturnsTrueWhenAtLeastSpendsMatches() {
        BuyCategoryConditionDTO dto = mock(BuyCategoryConditionDTO.class);
        when(dto.getCategory()).thenReturn(DRINKS_CATEGORY);
        when(dto.getOperator()).thenReturn(AT_LEAST);
        when(dto.getAmount()).thenReturn(null);
        when(dto.getSpends()).thenReturn(SPENDS);

        BuyCategoryCondition condition = new BuyCategoryCondition(dto);

        OrderPreviewItem item = mock(OrderPreviewItem.class);
        when(item.getId()).thenReturn(DRINK_ID);
        when(item.getTotalPrice()).thenReturn(2 * SPENDS);

        PurchasableDTO product = mock(PurchasableDTO.class);
        when(product.category()).thenReturn(DRINKS_CATEGORY);
        when(orderPreview.getPurchasableById(DRINK_ID)).thenReturn(product);

        when(orderPreview.getItems()).thenReturn(List.of(item));

        assertTrue(condition.evaluate(orderPreview));
    }

    @Test
    public void testEvaluateReturnsFalseWhenAtLeastSpendsDoesNotMatch() {
        BuyCategoryConditionDTO dto = mock(BuyCategoryConditionDTO.class);
        when(dto.getCategory()).thenReturn(DRINKS_CATEGORY);
        when(dto.getOperator()).thenReturn(AT_LEAST);
        when(dto.getAmount()).thenReturn(null);
        when(dto.getSpends()).thenReturn(SPENDS);

        BuyCategoryCondition condition = new BuyCategoryCondition(dto);

        OrderPreviewItem item = mock(OrderPreviewItem.class);
        when(item.getId()).thenReturn(DRINK_ID);
        when(item.getTotalPrice()).thenReturn(0.5F * SPENDS);

        PurchasableDTO product = mock(PurchasableDTO.class);
        when(product.category()).thenReturn(DRINKS_CATEGORY);
        when(orderPreview.getPurchasableById(DRINK_ID)).thenReturn(product);

        when(orderPreview.getItems()).thenReturn(List.of(item));

        assertFalse(condition.evaluate(orderPreview));
    }

    @Test
    public void testEvaluateReturnsTrueWhenExactlySpendsMatches() {
        BuyCategoryConditionDTO dto = mock(BuyCategoryConditionDTO.class);
        when(dto.getCategory()).thenReturn(DRINKS_CATEGORY);
        when(dto.getOperator()).thenReturn(EXACTLY);
        when(dto.getAmount()).thenReturn(null);
        when(dto.getSpends()).thenReturn(SPENDS);

        BuyCategoryCondition condition = new BuyCategoryCondition(dto);

        OrderPreviewItem item = mock(OrderPreviewItem.class);
        when(item.getId()).thenReturn(DRINK_ID);
        when(item.getTotalPrice()).thenReturn(SPENDS);

        PurchasableDTO product = mock(PurchasableDTO.class);
        when(product.category()).thenReturn(DRINKS_CATEGORY);
        when(orderPreview.getPurchasableById(DRINK_ID)).thenReturn(product);

        when(orderPreview.getItems()).thenReturn(List.of(item));

        assertTrue(condition.evaluate(orderPreview));
    }

    @Test
    public void testEvaluateReturnsFalseWhenExactlySpendsDoesNotMatch() {
        BuyCategoryConditionDTO dto = mock(BuyCategoryConditionDTO.class);
        when(dto.getCategory()).thenReturn(DRINKS_CATEGORY);
        when(dto.getOperator()).thenReturn(EXACTLY);
        when(dto.getAmount()).thenReturn(null);
        when(dto.getSpends()).thenReturn(SPENDS);

        BuyCategoryCondition condition = new BuyCategoryCondition(dto);

        OrderPreviewItem item = mock(OrderPreviewItem.class);
        when(item.getId()).thenReturn(DRINK_ID);
        when(item.getTotalPrice()).thenReturn(2 * SPENDS);

        PurchasableDTO product = mock(PurchasableDTO.class);
        when(product.category()).thenReturn(DRINKS_CATEGORY);
        when(orderPreview.getPurchasableById(DRINK_ID)).thenReturn(product);

        when(orderPreview.getItems()).thenReturn(List.of(item));

        assertFalse(condition.evaluate(orderPreview));
    }

    @Test
    public void testEvaluateReturnsTrueWhenAtMostSpendsMatches() {
        BuyCategoryConditionDTO dto = mock(BuyCategoryConditionDTO.class);
        when(dto.getCategory()).thenReturn(DRINKS_CATEGORY);
        when(dto.getOperator()).thenReturn(AT_MOST);
        when(dto.getAmount()).thenReturn(null);
        when(dto.getSpends()).thenReturn(SPENDS);

        BuyCategoryCondition condition = new BuyCategoryCondition(dto);

        OrderPreviewItem item = mock(OrderPreviewItem.class);
        when(item.getId()).thenReturn(DRINK_ID);
        when(item.getTotalPrice()).thenReturn(0.5F * SPENDS);

        PurchasableDTO product = mock(PurchasableDTO.class);
        when(product.category()).thenReturn(DRINKS_CATEGORY);
        when(orderPreview.getPurchasableById(DRINK_ID)).thenReturn(product);

        when(orderPreview.getItems()).thenReturn(List.of(item));

        assertTrue(condition.evaluate(orderPreview));
    }

    @Test
    public void testEvaluateReturnsFalseWhenAtMostSpendsDoesNotMatch() {
        BuyCategoryConditionDTO dto = mock(BuyCategoryConditionDTO.class);
        when(dto.getCategory()).thenReturn(DRINKS_CATEGORY);
        when(dto.getOperator()).thenReturn(AT_MOST);
        when(dto.getAmount()).thenReturn(null);
        when(dto.getSpends()).thenReturn(SPENDS);

        BuyCategoryCondition condition = new BuyCategoryCondition(dto);

        OrderPreviewItem item = mock(OrderPreviewItem.class);
        when(item.getId()).thenReturn(DRINK_ID);
        when(item.getTotalPrice()).thenReturn(2 * SPENDS);

        PurchasableDTO product = mock(PurchasableDTO.class);
        when(product.category()).thenReturn(DRINKS_CATEGORY);
        when(orderPreview.getPurchasableById(DRINK_ID)).thenReturn(product);

        when(orderPreview.getItems()).thenReturn(List.of(item));

        assertFalse(condition.evaluate(orderPreview));
    }

    @Test
    public void testEvaluateReturnsFalseWhenCategoryDoesNotMatch() {
        BuyCategoryConditionDTO dto = mock(BuyCategoryConditionDTO.class);
        when(dto.getCategory()).thenReturn(DRINKS_CATEGORY);
        when(dto.getOperator()).thenReturn(EXACTLY);
        when(dto.getAmount()).thenReturn(AMOUNT);
        when(dto.getSpends()).thenReturn(null);

        BuyCategoryCondition condition = new BuyCategoryCondition(dto);

        OrderPreviewItem item = mock(OrderPreviewItem.class);
        when(item.getId()).thenReturn(BURGER_ID);
        when(item.getAmount()).thenReturn(AMOUNT);

        PurchasableDTO product = mock(PurchasableDTO.class);
        when(product.category()).thenReturn(BURGERS_CATEGORY);
        when(orderPreview.getPurchasableById(BURGER_ID)).thenReturn(product);

        when(orderPreview.getItems()).thenReturn(List.of(item));

        assertFalse(condition.evaluate(orderPreview));
    }
}
