package ar.uba.fi.ingsoft1.buffet.promos.conditions.types.user.mail;

import ar.uba.fi.ingsoft1.buffet.promos.conditions.Condition;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.types.user.role.UserRoleCondition;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.types.user.role.UserRoleConditionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.types.user.role.UserRoleConditionMapper;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class UserMailConditionMapperTest {
    private static final String DOMAIN = "@fi.uba.ar";

    private final UserMailConditionMapper mapper = new UserMailConditionMapper ();

    @Test
    public void testToEntityMapsDTOtoEntityCorrectly() {
        UserMailConditionDTO dto = mock(UserMailConditionDTO.class);
        when(dto.getDomain()).thenReturn(DOMAIN);

        Condition condition = mapper.toEntity(dto);

        assertNotNull(condition);
        assertInstanceOf(UserMailCondition.class, condition);

        assertEquals(DOMAIN, ReflectionTestUtils.getField(condition, "domain"));
    }

    @Test
    public void testSupportedDTOClassReturnsCorrectClass() {
        assertEquals(UserMailConditionDTO.class, mapper.supportedDtoClass());
    }
}
