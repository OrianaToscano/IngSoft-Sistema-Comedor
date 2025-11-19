package ar.uba.fi.ingsoft1.buffet.promos.conditions.types.user.role;

import ar.uba.fi.ingsoft1.buffet.promos.conditions.Condition;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class UserRoleConditionMapperTest {
    private static final String ROLE = "USER";

    private final UserRoleConditionMapper mapper = new UserRoleConditionMapper ();

    @Test
    public void testToEntityMapsDTOtoEntityCorrectly() {
        UserRoleConditionDTO dto = mock(UserRoleConditionDTO.class);
        when(dto.getRole()).thenReturn(ROLE);

        Condition condition = mapper.toEntity(dto);

        assertNotNull(condition);
        assertInstanceOf(UserRoleCondition.class, condition);

        assertEquals(ROLE, ReflectionTestUtils.getField(condition, "expectedRole"));
    }

    @Test
    public void testSupportedDTOClassReturnsCorrectClass() {
        assertEquals(UserRoleConditionDTO.class, mapper.supportedDtoClass());
    }
}
