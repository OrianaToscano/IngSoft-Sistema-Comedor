package ar.uba.fi.ingsoft1.buffet.orders.purchasables;

import ar.uba.fi.ingsoft1.buffet.orders.dtos.PurchasableItem;

import java.util.List;

public record OrderCreationResult(
        boolean success,
        List<PurchasableItem> filteredPurchasables
) {
    public static OrderCreationResult createFailure(List<PurchasableItem> filteredPurchasables) {
        return new OrderCreationResult(false, filteredPurchasables);
    }

    public static OrderCreationResult createSuccess() {
        return new OrderCreationResult(true, List.of());
    }

    public boolean failed() {
        return !success;
    }
}
