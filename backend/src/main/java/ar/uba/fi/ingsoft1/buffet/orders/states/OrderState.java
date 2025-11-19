package ar.uba.fi.ingsoft1.buffet.orders.states;

import ar.uba.fi.ingsoft1.buffet.orders.Order;

public interface OrderState {
    String ADVANCE_ERROR = "Cannot advance from this state";
    String CANCEL_ERROR = "Order cannot be canceled at this state";

    OrderStatus getStatus();

    void nextStep(Order order) throws IllegalStateException;

    void cancel(Order order) throws IllegalStateException;

    <T> T accept(OrderStateVisitor<T> visitor);
}
