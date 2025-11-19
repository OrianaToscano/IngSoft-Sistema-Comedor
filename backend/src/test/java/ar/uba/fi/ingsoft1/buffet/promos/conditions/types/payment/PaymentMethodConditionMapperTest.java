package ar.uba.fi.ingsoft1.buffet.promos.conditions.types.payment;

import ar.uba.fi.ingsoft1.buffet.promos.conditions.Condition;
import ar.uba.fi.ingsoft1.buffet.promos.enums.PaymentMethod;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class PaymentMethodConditionMapperTest {
    private static final String PAYMENT_METHOD = "FIUBA_CREDITS";

    private final PaymentMethodConditionMapper mapper = new PaymentMethodConditionMapper();

    @Test
    public void testToEntityMapsDTOtoEntityCorrectly() {
        PaymentMethodConditionDTO dto = mock(PaymentMethodConditionDTO.class);
        when(dto.getPayment()).thenReturn(PAYMENT_METHOD);

        Condition condition = mapper.toEntity(dto);

        assertNotNull(condition);
        assertInstanceOf(PaymentMethodCondition.class, condition);

        assertEquals(PaymentMethod.valueOf(PAYMENT_METHOD), ReflectionTestUtils.getField(condition, "paymentMethod"));
    }

    @Test
    public void testSupportedDTOClassReturnsCorrectClass() {
        assertEquals(PaymentMethodConditionDTO.class, mapper.supportedDtoClass());
    }
}
