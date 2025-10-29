package ar.uba.fi.ingsoft1.buffet.orders.states;

import ar.uba.fi.ingsoft1.buffet.orders.Order;

public class CanceledState implements OrderState {
    public OrderStatus getStatus() {
        return OrderStatus.CANCELED;
    }

    public void nextStep(Order order) {
        throw new IllegalStateException();
    }

    public void cancel(Order order) {
        throw new IllegalStateException();
    }
}
