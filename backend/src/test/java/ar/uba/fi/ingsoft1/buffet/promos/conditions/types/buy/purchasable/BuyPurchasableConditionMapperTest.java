package ar.uba.fi.ingsoft1.buffet.promos.conditions.types.buy.purchasable;

import ar.uba.fi.ingsoft1.buffet.promos.conditions.Condition;
import ar.uba.fi.ingsoft1.buffet.promos.enums.QuantityOperator;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class BuyPurchasableConditionMapperTest {
    private static final Long PURCHASABLE_ID = 1L;
    private static final String OPERATOR = "EXACTLY";
    private static final Integer AMOUNT = 2;
    private static final Float SPENDS = 1000F;

    private final BuyPurchasableConditionMapper mapper = new BuyPurchasableConditionMapper();

    @Test
    public void testToEntityMapsDTOtoEntityCorrectly() {
        BuyPurchasableConditionDTO dto = mock(BuyPurchasableConditionDTO.class);
        when(dto.getPurchasableId()).thenReturn(PURCHASABLE_ID);
        when(dto.getOperator()).thenReturn(OPERATOR);
        when(dto.getAmount()).thenReturn(AMOUNT);
        when(dto.getSpends()).thenReturn(SPENDS);

        Condition condition = mapper.toEntity(dto);

        assertNotNull(condition);
        assertInstanceOf(BuyPurchasableCondition.class, condition);

        assertEquals(PURCHASABLE_ID, ReflectionTestUtils.getField(condition, "purchasableId"));
        assertEquals(QuantityOperator.EXACTLY, ReflectionTestUtils.getField(condition, "operator"));
        assertEquals(AMOUNT, ReflectionTestUtils.getField(condition, "amount"));
        assertEquals(SPENDS, ReflectionTestUtils.getField(condition, "spends"));
    }

    @Test
    public void testSupportedDTOClassReturnsCorrectClass() {
        assertEquals(BuyPurchasableConditionDTO.class, mapper.supportedDtoClass());
    }
}
