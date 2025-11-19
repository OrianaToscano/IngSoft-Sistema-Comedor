package ar.uba.fi.ingsoft1.buffet.promos.conditions.types.user.mail;

import ar.uba.fi.ingsoft1.buffet.promos.conditions.types.user.role.UserRoleCondition;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.types.user.role.UserRoleConditionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.preview.OrderPreview;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class UserMailConditionTest {
    private static final String DOMAIN_1 = "@fi.uba.ar";
    private static final String DOMAIN_2 = "@uba.ar";

    @Mock
    private OrderPreview orderPreview;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testEvaluateReturnsTrueWhenDomainMatches() {
        UserMailConditionDTO dto = mock(UserMailConditionDTO .class);

        when(dto.getDomain()).thenReturn(DOMAIN_1);

        UserMailCondition condition = new UserMailCondition(dto);

        when(orderPreview.getMail()).thenReturn(DOMAIN_1);

        assertTrue(condition.evaluate(orderPreview));
    }

    @Test
    public void testEvaluateReturnsFalseWhenDomainDoesNotMatch() {
        UserMailConditionDTO dto = mock(UserMailConditionDTO .class);

        when(dto.getDomain()).thenReturn(DOMAIN_1);

        UserMailCondition condition = new UserMailCondition(dto);

        when(orderPreview.getMail()).thenReturn(DOMAIN_2);

        assertFalse(condition.evaluate(orderPreview));
    }
}
