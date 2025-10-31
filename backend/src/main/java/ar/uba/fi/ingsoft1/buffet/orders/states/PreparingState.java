package ar.uba.fi.ingsoft1.buffet.orders.states;

import ar.uba.fi.ingsoft1.buffet.orders.Order;

public class PreparingState implements OrderState {
    public OrderStatus getStatus() {
        return OrderStatus.PREPARING;
    }

    public void nextStep(Order order) {
        order.setState(new CompletedState());
        order.setAcceptedTimestamp();
    }

    public void cancel(Order order) {
        throw new IllegalStateException();
    }
}
