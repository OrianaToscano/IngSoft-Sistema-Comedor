package ar.uba.fi.ingsoft1.buffet.purchasables.products;

import lombok.NonNull;

public record IngredientAmount(
        @NonNull Long ingredientId,
        @NonNull Integer neededAmount
) {
}
