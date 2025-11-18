package ar.uba.fi.ingsoft1.buffet.orders.states;

import ar.uba.fi.ingsoft1.buffet.orders.Order;

public class PendingState implements OrderState {
    public OrderStatus getStatus() {
        return OrderStatus.PENDING;
    }

    public void nextStep(Order order) {
        order.setState(new PreparingState());
        order.setAcceptedTimestamp();
    }

    public void cancel(Order order) {
        order.setState(new CanceledState());
    }

    public <T> T accept(OrderStateVisitor<T> visitor) {
        return visitor.visit(this);
    }
}
