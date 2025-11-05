package ar.uba.fi.ingsoft1.buffet.orders.purchasables;

import ar.uba.fi.ingsoft1.buffet.stock.PurchasableItem;

import java.util.List;

public record OrderCreationResult(
        boolean success,
        String message,
        List<PurchasableItem> filteredPurchasables
) {
    public static final String SUCCESS_MESSAGEs = "Order created successfully.";

    public static OrderCreationResult createFailure(String message, List<PurchasableItem> filteredPurchasables) {
        return new OrderCreationResult(false, message, filteredPurchasables);
    }

    public static OrderCreationResult createSuccess() {
        return new OrderCreationResult(true, SUCCESS_MESSAGEs, List.of());
    }

    public boolean failed() {
        return !success;
    }
}
