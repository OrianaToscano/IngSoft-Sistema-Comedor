package ar.uba.fi.ingsoft1.buffet.orders.states;

import ar.uba.fi.ingsoft1.buffet.orders.Order;

public interface OrderState {
    OrderStatus getStatus();

    void nextStep(Order order) throws IllegalStateException;

    void cancel(Order order) throws IllegalStateException;
}
