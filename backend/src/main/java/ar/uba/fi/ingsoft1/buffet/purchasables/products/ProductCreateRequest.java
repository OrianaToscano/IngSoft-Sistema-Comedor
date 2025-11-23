package ar.uba.fi.ingsoft1.buffet.purchasables.products;

import lombok.NonNull;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public record ProductCreateRequest(
        @NonNull String name,
        String description,
        String category,
        @NonNull Float price,
        @NonNull String photoUrl,
        @NonNull List<IngredientAmount> ingredients
) {
    public Map<Long, Integer> formatIngredientsAmount() {
        Map<Long, Integer> ingredientAmount = new HashMap<>();
        fillWithIngredientsData(ingredientAmount);

        return ingredientAmount;
    }

    private void fillWithIngredientsData(Map<Long, Integer> ingredientAmount) {
        for (IngredientAmount ingredient : ingredients) {
            ingredientAmount.put(
                    ingredient.ingredientId(),
                    ingredient.neededAmount());
        }
    }
}


