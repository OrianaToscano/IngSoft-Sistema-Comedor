package ar.uba.fi.ingsoft1.buffet.orders.dtos;

import lombok.NonNull;

public record PurchasableItem(
        @NonNull Long id,
        @NonNull String name,
        @NonNull Integer amount
) {
}
