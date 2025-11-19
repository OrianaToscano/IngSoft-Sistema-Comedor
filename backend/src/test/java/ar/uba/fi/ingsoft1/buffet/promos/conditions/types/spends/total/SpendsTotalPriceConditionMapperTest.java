package ar.uba.fi.ingsoft1.buffet.promos.conditions.types.spends.total;

import ar.uba.fi.ingsoft1.buffet.promos.conditions.Condition;
import ar.uba.fi.ingsoft1.buffet.promos.enums.QuantityOperator;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class SpendsTotalPriceConditionMapperTest {

    private static final String OPERATOR = "EXACTLY";
    private static final Float SPENDS = 1000F;

    private final SpendsTotalPriceConditionMapper mapper = new SpendsTotalPriceConditionMapper();

    @Test
    public void testToEntityMapsDTOtoEntityCorrectly() {
        SpendsTotalPriceConditionDTO dto = mock(SpendsTotalPriceConditionDTO.class);
        when(dto.getOperator()).thenReturn(OPERATOR);
        when(dto.getSpends()).thenReturn(SPENDS);

        Condition condition = mapper.toEntity(dto);

        assertNotNull(condition);
        assertInstanceOf(SpendsTotalPriceCondition.class, condition);

        assertEquals(QuantityOperator.EXACTLY, ReflectionTestUtils.getField(condition, "operator"));
        assertEquals(SPENDS, ReflectionTestUtils.getField(condition, "spends"));
    }

    @Test
    public void testSupportedDTOClassReturnsCorrectClass() {
        assertEquals(SpendsTotalPriceConditionDTO.class, mapper.supportedDtoClass());
    }
}
