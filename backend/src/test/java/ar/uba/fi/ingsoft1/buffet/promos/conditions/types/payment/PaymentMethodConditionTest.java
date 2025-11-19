package ar.uba.fi.ingsoft1.buffet.promos.conditions.types.payment;

import ar.uba.fi.ingsoft1.buffet.promos.conditions.Condition;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.types.buy.category.BuyCategoryCondition;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.types.buy.category.BuyCategoryConditionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.enums.PaymentMethod;
import ar.uba.fi.ingsoft1.buffet.promos.preview.OrderPreview;
import ar.uba.fi.ingsoft1.buffet.promos.preview.OrderPreviewItem;
import ar.uba.fi.ingsoft1.buffet.purchasables.dtos.PurchasableDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class PaymentMethodConditionTest {
    private static final String PAYMENT_METHOD_1 = "FIUBA_CREDITS";
    private static final String PAYMENT_METHOD_2 = "CASH";

    @Mock
    private OrderPreview orderPreview;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testEvaluateReturnsTrueWhenPaymentMethodMatches() {
        PaymentMethodConditionDTO dto = mock(PaymentMethodConditionDTO.class);

        when(dto.getPayment()).thenReturn(PAYMENT_METHOD_1);

        PaymentMethodCondition condition = new PaymentMethodCondition(dto);

        when(orderPreview.getPaymentMethod()).thenReturn(PaymentMethod.valueOf(PAYMENT_METHOD_1));

        assertTrue(condition.evaluate(orderPreview));
    }

    @Test
    public void testEvaluateReturnsFalseWhenPaymentMethodDoesNotMatch() {
        PaymentMethodConditionDTO dto = mock(PaymentMethodConditionDTO.class);

        when(dto.getPayment()).thenReturn(PAYMENT_METHOD_1);

        PaymentMethodCondition condition = new PaymentMethodCondition(dto);

        when(orderPreview.getPaymentMethod()).thenReturn(PaymentMethod.valueOf(PAYMENT_METHOD_2));

        assertFalse(condition.evaluate(orderPreview));
    }
}