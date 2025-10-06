package ar.uba.fi.ingsoft1.buffet.purchasables.combos;

import lombok.NonNull;

public record ProductAmount(
        @NonNull Long productId,
        @NonNull Integer neededAmount
) {
}
