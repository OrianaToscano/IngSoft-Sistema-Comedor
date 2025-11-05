package ar.uba.fi.ingsoft1.buffet.stock;

import ar.uba.fi.ingsoft1.buffet.purchasables.Purchasable;
import lombok.NonNull;

public record PurchasableItem(
        @NonNull Long id,
        @NonNull String name,
        @NonNull Integer amount
) {
    public PurchasableItem(Purchasable purchasable, int amount) {
        this(
                purchasable.getId(),
                purchasable.getName(),
                amount
        );
    }
}
