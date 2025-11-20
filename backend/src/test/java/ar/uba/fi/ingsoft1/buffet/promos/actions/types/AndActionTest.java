package ar.uba.fi.ingsoft1.buffet.promos.actions.types;

import ar.uba.fi.ingsoft1.buffet.promos.actions.Action;
import ar.uba.fi.ingsoft1.buffet.promos.preview.OrderPreview;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.mockito.Mock;

import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;


public class AndActionTest {

    @Mock
    private OrderPreview orderPreview;

    @Test
    public void testApplyExecutesBothChildActionsInCorrectOrder() {
        AndAction andAction = new AndAction();

        Action left = mock(Action.class);
        Action right = mock(Action.class);

        andAction.setLeft(left);
        andAction.setRight(right);

        andAction.apply(orderPreview);

        InOrder inOrder = inOrder(right, left);

        inOrder.verify(right).apply(orderPreview);
        inOrder.verify(left).apply(orderPreview);
    }
}
