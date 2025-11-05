package ar.uba.fi.ingsoft1.buffet.purchasables;

import ar.uba.fi.ingsoft1.buffet.purchasables.combos.Combo;
import ar.uba.fi.ingsoft1.buffet.purchasables.products.Product;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class IngredientGetterVisitor implements PurchasableVisitor<Map<Long, Integer>> {

    private final PurchasableRepository purchasableRepository;

    public IngredientGetterVisitor(PurchasableRepository purchasableRepository) {
        this.purchasableRepository = purchasableRepository;
    }

    @Override
    public Map<Long, Integer> visit(Product product) {
        return product.getComponents();
    }

    @Override
    public Map<Long, Integer> visit(Combo combo) {
        Map<Long, Integer> ingredients = new HashMap<>();

        for (Map.Entry<Long, Integer> neededPurchasable : combo.getComponents().entrySet()) {
            fillWithProductIngredients(ingredients, neededPurchasable);
        }

        return ingredients;
    }

    private void fillWithProductIngredients(Map<Long, Integer> ingredients, Map.Entry<Long, Integer> neededPurchasable) {
        Purchasable purchasable = purchasableRepository.findById(neededPurchasable.getKey())
                .orElseThrow();

        addAllIngredientsFrom(ingredients, purchasable, neededPurchasable.getValue());
    }

    private void addAllIngredientsFrom(Map<Long, Integer> ingredients, Purchasable purchasable, Integer productAmount) {
        purchasable.accept(this).forEach((ingredientId, neededAmount) -> {
                Integer newAmount = ingredients.getOrDefault(ingredientId, 0) + neededAmount * productAmount;
                ingredients.put(ingredientId, newAmount);
            }
        );
    }
}
