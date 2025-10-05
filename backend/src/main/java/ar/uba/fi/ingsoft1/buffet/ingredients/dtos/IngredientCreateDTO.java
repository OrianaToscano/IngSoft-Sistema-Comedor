package ar.uba.fi.ingsoft1.buffet.ingredients.dtos;

import ar.uba.fi.ingsoft1.buffet.ingredients.Ingredient;
import lombok.NonNull;

public record IngredientCreateDTO(
        @NonNull String name,
        @NonNull Integer stock,
        @NonNull String unit,
        @NonNull Integer minimumStock
) {
    public Ingredient asIngredient() {
        return new Ingredient(name, stock, unit, minimumStock);
    }
}
