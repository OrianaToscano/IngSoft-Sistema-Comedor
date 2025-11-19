package ar.uba.fi.ingsoft1.buffet.promos.actions.types.discount.total;

import ar.uba.fi.ingsoft1.buffet.promos.actions.Action;
import ar.uba.fi.ingsoft1.buffet.promos.enums.DiscountType;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;


public class TotalDiscountMapperTest {

    private static final String PERCENTAGE = "PERCENTAGE";
    private static final Integer PERCENTAGE_VALUE = 10;

    private final TotalDiscountActionMapper mapper = new TotalDiscountActionMapper();

    @Test
    public void testToEntityMapsDTOtoEntityCorrectly() {
        TotalDiscountActionDTO dto = mock(TotalDiscountActionDTO.class);
        when(dto.getDiscountType()).thenReturn(PERCENTAGE);
        when(dto.getDiscountValue()).thenReturn(PERCENTAGE_VALUE);

        Action action = mapper.toEntity(dto);

        assertNotNull(action);
        assertInstanceOf(TotalDiscountAction.class, action);

        assertEquals(DiscountType.PERCENTAGE, ReflectionTestUtils.getField(action, "discountType"));
        assertEquals(PERCENTAGE_VALUE, ReflectionTestUtils.getField(action, "discountValue"));
    }

    @Test
    public void testSupportedDTOClassReturnsCorrectClass() {
        assertEquals(TotalDiscountActionDTO.class, mapper.supportedDtoClass());
    }
}
