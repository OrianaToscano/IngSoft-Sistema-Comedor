package ar.uba.fi.ingsoft1.buffet.promos.conditions.types.buy.category;

import ar.uba.fi.ingsoft1.buffet.promos.conditions.Condition;
import ar.uba.fi.ingsoft1.buffet.promos.enums.QuantityOperator;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class BuyCategoryConditionMapperTest {

    private static final String CATEGORY = "burgers";
    private static final String OPERATOR = "EXACTLY";
    private static final Integer AMOUNT = 2;
    private static final Float SPENDS = 1000F;

    private final BuyCategoryConditionMapper mapper = new BuyCategoryConditionMapper();

    @Test
    public void testToEntityMapsDTOtoEntityCorrectly() {
        BuyCategoryConditionDTO dto = mock(BuyCategoryConditionDTO.class);
        when(dto.getCategory()).thenReturn(CATEGORY);
        when(dto.getOperator()).thenReturn(OPERATOR);
        when(dto.getAmount()).thenReturn(AMOUNT);
        when(dto.getSpends()).thenReturn(SPENDS);

        Condition condition = mapper.toEntity(dto);

        assertNotNull(condition);
        assertInstanceOf(BuyCategoryCondition.class, condition);

        assertEquals(CATEGORY, ReflectionTestUtils.getField(condition, "category"));
        assertEquals(QuantityOperator.EXACTLY, ReflectionTestUtils.getField(condition, "operator"));
        assertEquals(AMOUNT, ReflectionTestUtils.getField(condition, "amount"));
        assertEquals(SPENDS, ReflectionTestUtils.getField(condition, "spends"));
    }

    @Test
    public void testSupportedDTOClassReturnsCorrectClass() {
        assertEquals(BuyCategoryConditionDTO.class, mapper.supportedDtoClass());
    }
}
