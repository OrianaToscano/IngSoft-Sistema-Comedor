package ar.uba.fi.ingsoft1.buffet.orders.states;

import java.util.function.Supplier;

public enum OrderStatus {
    CANCELED(CanceledState::new),
    PENDING(PendingState::new),
    PREPARING(PreparingState::new),
    COMPLETED(CompletedState::new),
    DELIVERED(DeliveredState::new);
    
    private final Supplier<? extends OrderState> stateInstance;

    OrderStatus(Supplier<? extends OrderState> supplier) {
        stateInstance = supplier;
    }

    public OrderState createState() {
        return stateInstance.get();
    }
}
