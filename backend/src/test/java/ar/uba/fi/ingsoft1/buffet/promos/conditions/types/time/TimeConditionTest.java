package ar.uba.fi.ingsoft1.buffet.promos.conditions.types.time;

import ar.uba.fi.ingsoft1.buffet.promos.preview.OrderPreview;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.MockitoAnnotations;

import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;


public class TimeConditionTest {
    private static final Integer HOUR = 18;
    private static final Integer MINUTE = 30;
    private static final String AFTER = "AFTER";
    private static final String BEFORE = "BEFORE";

    private final static LocalTime FIXED_TIME = LocalTime.of(HOUR, MINUTE);

    @Mock
    private OrderPreview orderPreview;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    private TimeCondition createCondition(Integer hour, Integer minute, String operator) {
        TimeConditionDTO dto = mock(TimeConditionDTO.class);
        when(dto.getHour()).thenReturn(hour);
        when(dto.getMinute()).thenReturn(minute);
        when(dto.getOperator()).thenReturn(operator);

        return new TimeCondition(dto);
    }

    @Test
    public void testEvaluateReturnsTrueWhenAfterTimeMatches() {
        TimeCondition condition = createCondition(HOUR - 1, MINUTE - 10, AFTER);

        try (MockedStatic<LocalTime> mockedTime = mockStatic(LocalTime.class);
             MockedStatic<ZoneId> mockedZone = mockStatic(ZoneId.class)) {
            mockedZone.when(() -> ZoneId.of(anyString())).thenReturn(ZoneOffset.ofHours(-3));
            mockedTime.when(() -> LocalTime.now(any(ZoneId.class))).thenReturn(FIXED_TIME);
            assertTrue(condition.evaluate(orderPreview));
        }
    }

    @Test
    public void testEvaluateReturnsFalseWhenAfterTimeDoesNotMatch() {
        TimeCondition condition = createCondition(HOUR + 1, MINUTE + 10, AFTER);

        try (MockedStatic<LocalTime> mockedTime = mockStatic(LocalTime.class);
             MockedStatic<ZoneId> mockedZone = mockStatic(ZoneId.class)) {
            mockedZone.when(() -> ZoneId.of(anyString())).thenReturn(ZoneOffset.ofHours(-3));
            mockedTime.when(() -> LocalTime.now(any(ZoneId.class))).thenReturn(FIXED_TIME);
            assertFalse(condition.evaluate(orderPreview));
        }
    }

    @Test
    public void testEvaluateReturnsTrueWhenBeforeTimeMatches() {
        TimeCondition condition = createCondition(HOUR + 1, MINUTE + 10, BEFORE);

        try (MockedStatic<LocalTime> mockedTime = mockStatic(LocalTime.class);
             MockedStatic<ZoneId> mockedZone = mockStatic(ZoneId.class)) {
            mockedZone.when(() -> ZoneId.of(anyString())).thenReturn(ZoneOffset.ofHours(-3));
            mockedTime.when(() -> LocalTime.now(any(ZoneId.class))).thenReturn(FIXED_TIME);
            assertTrue(condition.evaluate(orderPreview));
        }
    }

    @Test
    public void testEvaluateReturnsFalseWhenBeforeTimeDoesNotMatch() {
        TimeCondition condition = createCondition(HOUR - 1, MINUTE - 10, BEFORE);

        try (MockedStatic<LocalTime> mockedTime = mockStatic(LocalTime.class);
             MockedStatic<ZoneId> mockedZone = mockStatic(ZoneId.class)) {
            mockedZone.when(() -> ZoneId.of(anyString())).thenReturn(ZoneOffset.ofHours(-3));
            mockedTime.when(() -> LocalTime.now(any(ZoneId.class))).thenReturn(FIXED_TIME);
            assertFalse(condition.evaluate(orderPreview));
        }
    }
}
