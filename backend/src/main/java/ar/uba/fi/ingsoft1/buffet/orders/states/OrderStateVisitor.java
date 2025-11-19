package ar.uba.fi.ingsoft1.buffet.orders.states;

public interface OrderStateVisitor<T> {
    T visit(PendingState state);

    T visit(PreparingState state);

    T visit(CompletedState state);

    T visit(DeliveredState state);

    T visit(CanceledState state);
}
