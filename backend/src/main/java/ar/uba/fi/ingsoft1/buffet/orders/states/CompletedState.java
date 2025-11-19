package ar.uba.fi.ingsoft1.buffet.orders.states;

import ar.uba.fi.ingsoft1.buffet.orders.Order;

public class CompletedState implements OrderState {
    public OrderStatus getStatus() {
        return OrderStatus.COMPLETED;
    }

    public void nextStep(Order order) {
        order.setState(new DeliveredState());
    }

    public void cancel(Order order) {
        throw new IllegalStateException(OrderState.CANCEL_ERROR);
    }

    public <T> T accept(OrderStateVisitor<T> visitor) {
        return visitor.visit(this);
    }
}
