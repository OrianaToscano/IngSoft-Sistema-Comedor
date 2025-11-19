package ar.uba.fi.ingsoft1.buffet.promos.actions.types.discount.purchasable;

import ar.uba.fi.ingsoft1.buffet.promos.actions.Action;
import ar.uba.fi.ingsoft1.buffet.promos.enums.DiscountType;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class PurchasableDiscountMapperTest {
    private static final Long PURCHASABLE_ID = 1L;
    private static final Integer AMOUNT = 2;
    private static final String PERCENTAGE = "PERCENTAGE";
    private static final Integer PERCENTAGE_VALUE = 10;

    private final PurchasableDiscountActionMapper mapper = new PurchasableDiscountActionMapper();

    @Test
    public void testToEntityMapsDTOtoEntityCorrectly() {
        PurchasableDiscountActionDTO dto = mock(PurchasableDiscountActionDTO.class);
        when(dto.getPurchasableId()).thenReturn(PURCHASABLE_ID);
        when(dto.getAmount()).thenReturn(AMOUNT);
        when(dto.getDiscountType()).thenReturn(PERCENTAGE);
        when(dto.getDiscountValue()).thenReturn(PERCENTAGE_VALUE);

        Action action = mapper.toEntity(dto);

        assertNotNull(action);
        assertInstanceOf(PurchasableDiscountAction.class, action);

        assertEquals(PURCHASABLE_ID, ReflectionTestUtils.getField(action, "purchasableId"));
        assertEquals(AMOUNT, ReflectionTestUtils.getField(action, "amount"));
        assertEquals(DiscountType.PERCENTAGE, ReflectionTestUtils.getField(action, "discountType"));
        assertEquals(PERCENTAGE_VALUE, ReflectionTestUtils.getField(action, "discountValue"));
    }

    @Test
    public void testSupportedDTOClassReturnsCorrectClass() {
        assertEquals(PurchasableDiscountActionDTO.class, mapper.supportedDtoClass());
    }
}
