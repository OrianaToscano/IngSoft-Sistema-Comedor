package ar.uba.fi.ingsoft1.buffet.ingredients.dtos;

import ar.uba.fi.ingsoft1.buffet.ingredients.Ingredient;

import java.util.Optional;

public record IngredientUpdateDTO(Optional<Integer> stock) {
    public Ingredient applyTo(Ingredient ingredient) {
        stock.ifPresent(amount -> {
            if (ingredient.getStock() + amount < 0) {
                throw new IllegalArgumentException("Stock cannot be negative");
            }
            ingredient.setStock(ingredient.getStock() + amount);
        });
        return ingredient;
    }
}
