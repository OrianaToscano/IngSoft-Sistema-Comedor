package ar.uba.fi.ingsoft1.buffet.promos.actions.types.discount.category;

import ar.uba.fi.ingsoft1.buffet.promos.actions.Action;
import ar.uba.fi.ingsoft1.buffet.promos.enums.DiscountType;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;


public class CategoryDiscountMapperTest {

    private static final String CATEGORY = "drinks";
    private static final Integer AMOUNT = 2;
    private static final String PERCENTAGE = "PERCENTAGE";
    private static final Integer PERCENTAGE_VALUE = 10;

    private final CategoryDiscountActionMapper mapper = new CategoryDiscountActionMapper();

    @Test
    public void testToEntityMapsDTOtoEntityCorrectly() {
        CategoryDiscountActionDTO dto = mock(CategoryDiscountActionDTO.class);
        when(dto.getCategory()).thenReturn(CATEGORY);
        when(dto.getAmount()).thenReturn(AMOUNT);
        when(dto.getDiscountType()).thenReturn(PERCENTAGE);
        when(dto.getDiscountValue()).thenReturn(PERCENTAGE_VALUE);

        Action action = mapper.toEntity(dto);

        assertNotNull(action);
        assertInstanceOf(CategoryDiscountAction.class, action);

        assertEquals(CATEGORY, ReflectionTestUtils.getField(action, "category"));
        assertEquals(AMOUNT, ReflectionTestUtils.getField(action, "amount"));
        assertEquals(DiscountType.PERCENTAGE, ReflectionTestUtils.getField(action, "discountType"));
        assertEquals(PERCENTAGE_VALUE, ReflectionTestUtils.getField(action, "discountValue"));
    }

    @Test
    public void testSupportedDTOClassReturnsCorrectClass() {
        assertEquals(CategoryDiscountActionDTO.class, mapper.supportedDtoClass());
    }
}
