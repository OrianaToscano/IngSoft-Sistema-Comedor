package ar.uba.fi.ingsoft1.buffet.orders;

import ar.uba.fi.ingsoft1.buffet.orders.states.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

public class OrderStateTest {

    Order testOrder;

    @BeforeEach
    void setUp() {
        testOrder = mock(Order.class);
    }

    @Test
    void pendingStateNextStepIsPreparingStateAndSetsAcceptedTimestamp() {

        PendingState state = new PendingState();

        state.nextStep(testOrder);

        verify(testOrder).setState(isA(PreparingState.class));
        verify(testOrder).setAcceptedTimestamp();
        assertEquals(OrderStatus.PENDING, state.getStatus());
    }

    @Test
    void pendingCancelSetsToCanceled() {

        PendingState state = new PendingState();

        state.cancel(testOrder);

        assertEquals(OrderStatus.PENDING, state.getStatus());
        verify(testOrder).setState(isA(CanceledState.class));
    }

    @Test
    void preparingNextStepIsCompletedAndSetsCompletedTimestamp() {

        PreparingState state = new PreparingState();

        state.nextStep(testOrder);

        verify(testOrder).setState(isA(CompletedState.class));
        verify(testOrder).setCompletedTimestamp();
        assertEquals(OrderStatus.PREPARING, state.getStatus());
    }

    @Test
    void preparingCancelThrows() {

        PreparingState state = new PreparingState();

        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> state.cancel(testOrder));
        assertEquals(OrderState.CANCEL_ERROR, ex.getMessage());
        assertEquals(OrderStatus.PREPARING, state.getStatus());
    }

    @Test
    void completedNextStepIsDelivered() {

        CompletedState state = new CompletedState();

        state.nextStep(testOrder);

        verify(testOrder).setState(isA(DeliveredState.class));
        assertEquals(OrderStatus.COMPLETED, state.getStatus());
    }

    @Test
    void completedCancelThrows() {

        CompletedState state = new CompletedState();

        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> state.cancel(testOrder));
        assertEquals(OrderState.CANCEL_ERROR, ex.getMessage());
        assertEquals(OrderStatus.COMPLETED, state.getStatus());
    }

    @Test
    void deliveredNextStepAndCancelThrow() {

        DeliveredState state = new DeliveredState();

        IllegalStateException ex1 = assertThrows(IllegalStateException.class, () -> state.nextStep(testOrder));
        assertEquals(OrderState.ADVANCE_ERROR, ex1.getMessage());

        IllegalStateException ex2 = assertThrows(IllegalStateException.class, () -> state.cancel(testOrder));
        assertEquals(OrderState.CANCEL_ERROR, ex2.getMessage());

        assertEquals(OrderStatus.DELIVERED, state.getStatus());
    }

    @Test
    void canceledNextStepAndCancelThrow() {

        CanceledState state = new CanceledState();

        IllegalStateException ex1 = assertThrows(IllegalStateException.class, () -> state.nextStep(testOrder));
        assertEquals(OrderState.ADVANCE_ERROR, ex1.getMessage());

        IllegalStateException ex2 = assertThrows(IllegalStateException.class, () -> state.cancel(testOrder));
        assertEquals(OrderState.CANCEL_ERROR, ex2.getMessage());

        assertEquals(OrderStatus.CANCELED, state.getStatus());
    }

    @Test
    void stateCanBeCreatedThroughTheStatus() {

        OrderStatus status = OrderStatus.CANCELED;
        OrderState state = status.createState();

        IllegalStateException ex1 = assertThrows(IllegalStateException.class, () -> state.nextStep(testOrder));
        assertEquals(OrderState.ADVANCE_ERROR, ex1.getMessage());

        IllegalStateException ex2 = assertThrows(IllegalStateException.class, () -> state.cancel(testOrder));
        assertEquals(OrderState.CANCEL_ERROR, ex2.getMessage());

        assertEquals(OrderStatus.CANCELED, state.getStatus());
    }
}