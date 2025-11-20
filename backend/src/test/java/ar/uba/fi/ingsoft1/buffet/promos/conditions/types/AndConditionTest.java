package ar.uba.fi.ingsoft1.buffet.promos.conditions.types;

import ar.uba.fi.ingsoft1.buffet.promos.conditions.Condition;
import ar.uba.fi.ingsoft1.buffet.promos.preview.OrderPreview;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;


public class AndConditionTest {

    @Mock
    private OrderPreview orderPreview;

    @Test
    public void testEvaluateReturnsTrueWhenBothConditionsAreTrue() {
        AndCondition andCondition = new AndCondition();

        Condition left = mock(Condition.class);
        Condition right = mock(Condition.class);

        when(left.evaluate(orderPreview)).thenReturn(true);
        when(right.evaluate(orderPreview)).thenReturn(true);

        andCondition.setLeft(left);
        andCondition.setRight(right);

        assertTrue(andCondition.evaluate(orderPreview));
    }

    @Test
    public void testEvaluateReturnsFalseWhenRightConditionIsFalse() {
        AndCondition andCondition = new AndCondition();

        Condition left = mock(Condition.class);
        Condition right = mock(Condition.class);

        when(left.evaluate(orderPreview)).thenReturn(true);
        when(right.evaluate(orderPreview)).thenReturn(false);

        andCondition.setLeft(left);
        andCondition.setRight(right);

        assertFalse(andCondition.evaluate(orderPreview));
    }

    @Test
    public void testEvaluateReturnsFalseWhenLeftConditionIsFalse() {
        AndCondition andCondition = new AndCondition();

        Condition left = mock(Condition.class);
        Condition right = mock(Condition.class);

        when(left.evaluate(orderPreview)).thenReturn(false);
        when(right.evaluate(orderPreview)).thenReturn(true);

        andCondition.setLeft(left);
        andCondition.setRight(right);

        assertFalse(andCondition.evaluate(orderPreview));

        verify(right, never()).evaluate(any());
    }
}
