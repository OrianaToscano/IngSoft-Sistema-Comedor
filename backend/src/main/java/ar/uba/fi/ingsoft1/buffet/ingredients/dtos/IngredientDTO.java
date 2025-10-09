package ar.uba.fi.ingsoft1.buffet.ingredients.dtos;

import ar.uba.fi.ingsoft1.buffet.ingredients.Ingredient;

public record IngredientDTO(
        long id,
        String name,
        int stock,
        String unit,
        int minimumStock
) {
    public IngredientDTO(Ingredient ingredient) {
        this(ingredient.getId(), ingredient.getName(), ingredient.getStock(), ingredient.getUnit(), ingredient.getMinimumStock());
    }
}
