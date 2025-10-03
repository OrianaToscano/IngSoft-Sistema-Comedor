package ar.uba.fi.ingsoft1.buffet.ingredients.dtos;

import ar.uba.fi.ingsoft1.buffet.ingredients.Ingredient;

import java.util.Optional;

public record IngredientUpdateDTO(
        Optional<Integer> newStock
) {
    public Ingredient applyTo(Ingredient ingredient) {
        newStock.ifPresent(ingredient::setStock);
        return ingredient;
    }
}
