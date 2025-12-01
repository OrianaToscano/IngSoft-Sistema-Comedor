package ar.uba.fi.ingsoft1.buffet.promos.conditions.types.time;

import ar.uba.fi.ingsoft1.buffet.promos.conditions.Condition;
import ar.uba.fi.ingsoft1.buffet.promos.enums.OrderOperator;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;


public class TimeConditionMapperTest {
    private static final Integer HOUR = 18;
    private static final Integer MINUTE = 30;
    private static final String OPERATOR = "AFTER";

    private final TimeConditionMapper mapper = new TimeConditionMapper();

    @Test
    public void testToEntityMapsDTOtoEntityCorrectly() {
        TimeConditionDTO dto = mock(TimeConditionDTO.class);
        when(dto.getHour()).thenReturn(HOUR);
        when(dto.getMinute()).thenReturn(MINUTE);
        when(dto.getOperator()).thenReturn(OPERATOR);

        Condition condition = mapper.toEntity(dto);

        assertNotNull(condition);
        assertInstanceOf(TimeCondition.class, condition);

        assertEquals(LocalTime.of(HOUR, MINUTE), ReflectionTestUtils.getField(condition, "time"));
        assertEquals(OrderOperator.AFTER, ReflectionTestUtils.getField(condition, "operator"));
    }

    @Test
    public void testSupportedDTOClassReturnsCorrectClass() {
        assertEquals(TimeConditionDTO.class, mapper.supportedDtoClass());
    }
}
