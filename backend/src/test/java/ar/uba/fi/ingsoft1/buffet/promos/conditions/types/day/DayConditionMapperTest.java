package ar.uba.fi.ingsoft1.buffet.promos.conditions.types.day;

import ar.uba.fi.ingsoft1.buffet.promos.conditions.Condition;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.DayOfWeek;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class DayConditionMapperTest {
    private static final String DAY = "MONDAY";

    private final DayConditionMapper mapper = new DayConditionMapper();

    @Test
    public void testToEntityMapsDTOtoEntityCorrectly() {
        DayConditionDTO dto = mock(DayConditionDTO .class);
        when(dto.getDay()).thenReturn(DAY);

        Condition condition = mapper.toEntity(dto);

        assertNotNull(condition);
        assertInstanceOf(DayCondition.class, condition);

        assertEquals(DayOfWeek.valueOf(DAY), ReflectionTestUtils.getField(condition, "dayOfWeek"));
    }

    @Test
    public void testSupportedDTOClassReturnsCorrectClass() {
        assertEquals(DayConditionDTO.class, mapper.supportedDtoClass());
    }
}
