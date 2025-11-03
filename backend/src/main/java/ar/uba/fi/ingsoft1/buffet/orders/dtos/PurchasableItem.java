package ar.uba.fi.ingsoft1.buffet.orders.dtos;

import ar.uba.fi.ingsoft1.buffet.orders.purchasables.OrderPurchasable;
import lombok.NonNull;

public record PurchasableItem(
        @NonNull Long id,
        @NonNull String name,
        @NonNull Integer amount
) {
    public PurchasableItem(OrderPurchasable orderPurchasable) {
        this(
                orderPurchasable.getPurchasable().getId(),
                orderPurchasable.getPurchasable().getName(),
                orderPurchasable.getAmount()
        );
    }
}
