package ar.uba.fi.ingsoft1.buffet.ingredients.dtos;

import ar.uba.fi.ingsoft1.buffet.ingredients.Ingredient;
import ar.uba.fi.ingsoft1.buffet.ingredients.IngredientImplementation;
import lombok.NonNull;

public record IngredientCreateDTO(
        @NonNull String name,
        @NonNull int stock,
        @NonNull String unit,
        @NonNull int minimumStock
) {
    public Ingredient asIngredient() {
        return new IngredientImplementation(name, stock, unit, minimumStock);
    }
}
