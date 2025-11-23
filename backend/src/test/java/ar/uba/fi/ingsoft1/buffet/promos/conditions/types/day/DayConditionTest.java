package ar.uba.fi.ingsoft1.buffet.promos.conditions.types.day;

import ar.uba.fi.ingsoft1.buffet.promos.preview.OrderPreview;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.MockitoAnnotations;

import java.time.DayOfWeek;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


public class DayConditionTest {

    private final static LocalDateTime FIXED_MONDAY = LocalDateTime.of(2025, 11, 17, 12, 0, 0);
    private final static String MONDAY = "MONDAY";
    private final static String TUESDAY = "TUESDAY";

    @Mock
    private OrderPreview orderPreview;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    private DayCondition createCondition(String day) {
        DayConditionDTO dto = mock(DayConditionDTO.class);
        when(dto.getDay()).thenReturn(day);

        return new DayCondition(dto);
    }

    @Test
    public void testEvaluateReturnsTrueWhenDayMatches() {
        DayCondition condition = createCondition(MONDAY);
        assertEquals(DayOfWeek.MONDAY, FIXED_MONDAY.getDayOfWeek());

        try (MockedStatic<LocalDateTime> mockedTime = mockStatic(LocalDateTime.class)) {
            mockedTime.when(LocalDateTime::now).thenReturn(FIXED_MONDAY);
            assertTrue(condition.evaluate(orderPreview));
        }
    }

    @Test
    public void testEvaluateReturnsFalseWhenDayDoesNotMatch() {
        DayCondition condition = createCondition(TUESDAY);
        assertEquals(DayOfWeek.MONDAY, FIXED_MONDAY.getDayOfWeek());

        try (MockedStatic<LocalDateTime> mockedTime = mockStatic(LocalDateTime.class)) {
            mockedTime.when(LocalDateTime::now).thenReturn(FIXED_MONDAY);
            assertFalse(condition.evaluate(orderPreview));
        }
    }
}
