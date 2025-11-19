package ar.uba.fi.ingsoft1.buffet.promos.conditions.types.user.role;

import ar.uba.fi.ingsoft1.buffet.promos.conditions.types.payment.PaymentMethodCondition;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.types.payment.PaymentMethodConditionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.enums.PaymentMethod;
import ar.uba.fi.ingsoft1.buffet.promos.preview.OrderPreview;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class UserRoleConditionTest {
    private static final String ROLE_1 = "USER";
    private static final String ROLE_2 = "ADMIN";

    @Mock
    private OrderPreview orderPreview;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testEvaluateReturnsTrueWhenRoleMatches() {
        UserRoleConditionDTO dto = mock(UserRoleConditionDTO .class);

        when(dto.getRole()).thenReturn(ROLE_1);

        UserRoleCondition condition = new UserRoleCondition(dto);

        when(orderPreview.getRole()).thenReturn(ROLE_1);

        assertTrue(condition.evaluate(orderPreview));
    }

    @Test
    public void testEvaluateReturnsFalseWhenRoleDoesNotMatchWithHigherAuthority() {
        UserRoleConditionDTO dto = mock(UserRoleConditionDTO .class);

        when(dto.getRole()).thenReturn(ROLE_2);

        UserRoleCondition condition = new UserRoleCondition(dto);

        when(orderPreview.getRole()).thenReturn(ROLE_1);

        assertFalse(condition.evaluate(orderPreview));
    }

    @Test
    public void testEvaluateReturnsFalseWhenRoleDoesNotMatchWithLowerAuthority() {
        UserRoleConditionDTO dto = mock(UserRoleConditionDTO .class);

        when(dto.getRole()).thenReturn(ROLE_1);

        UserRoleCondition condition = new UserRoleCondition(dto);

        when(orderPreview.getRole()).thenReturn(ROLE_2);

        assertFalse(condition.evaluate(orderPreview));
    }
}
