package ar.uba.fi.ingsoft1.buffet.stock;

import ar.uba.fi.ingsoft1.buffet.common.exception.NotEnoughStockException;
import ar.uba.fi.ingsoft1.buffet.common.exception.PurchasableNotFoundException;
import ar.uba.fi.ingsoft1.buffet.ingredients.Ingredient;
import ar.uba.fi.ingsoft1.buffet.ingredients.IngredientRepository;
import ar.uba.fi.ingsoft1.buffet.purchasables.IngredientGetterVisitor;
import ar.uba.fi.ingsoft1.buffet.purchasables.Purchasable;
import ar.uba.fi.ingsoft1.buffet.purchasables.PurchasableRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class StockService implements StockOrderService, StockPurchasableService {

    private final IngredientRepository ingredientRepository;
    private final PurchasableRepository purchasableRepository;

    public StockService(IngredientRepository ingredientRepository, PurchasableRepository purchasableRepository) {
        this.ingredientRepository = ingredientRepository;
        this.purchasableRepository = purchasableRepository;
    }

    public void validateThereIsEnoughStock(List<PurchasableItem> purchasables) {
        Map<Long, Integer> requiredIngredients = getAllRequiredIngredients(purchasables);
        List<Ingredient> ingredients = ingredientRepository.findAllById(requiredIngredients.keySet());

        if (isOneIngredientNotAvailable(requiredIngredients, ingredients)) {
            throw new NotEnoughStockException();
        }
    }

    public List<PurchasableItem> getPurchasablesWithNotEnoughIngredients(List<PurchasableItem> purchasables) {
        List<PurchasableItem> filteredPurchasables = new ArrayList<>();

        Map<Long, Integer> ingredientStocks = getAllAvailableIngredientsFor(purchasables);

        for (PurchasableItem item : purchasables) {
            Purchasable purchasable = purchasableRepository.findById(item.id()).orElseThrow();

            Map<Long, Integer> requiredIngredients = purchasable.accept(new IngredientGetterVisitor(purchasableRepository));

            int availablePurchasableAmount = computeAndConsumeAvailableQuantity(requiredIngredients, ingredientStocks, item.amount());
            filteredPurchasables.add(new PurchasableItem(item.id(), item.name(), availablePurchasableAmount));
        }

        return filteredPurchasables;
    }

    public void discountStockFromIngredients(List<PurchasableItem> purchasables) {
        Map<Long, Integer> requiredIngredients = getAllRequiredIngredients(purchasables);
        List<Ingredient> ingredientsForUpdate = ingredientRepository.findAllById(requiredIngredients.keySet());

        for (Ingredient ingredient : ingredientsForUpdate) {
            Long id = ingredient.getId();
            Integer stockNeeded = requiredIngredients.getOrDefault(id, 0);

            int currentStock = ingredient.getStock();
            ingredient.setStock(currentStock - stockNeeded);
        }

        ingredientRepository.saveAll(ingredientsForUpdate);
    }

    public int purchasableAvailabilityAmount(Purchasable purchasable) {
        Map<Long, Integer> requiredIngredients = purchasable.accept(new IngredientGetterVisitor(purchasableRepository));
        Map<Long, Integer> ingredientStocks = getAllIngredientsWithAvailabilityAmount(requiredIngredients);

        return computeAndConsumeAvailableQuantity(requiredIngredients, ingredientStocks, Integer.MAX_VALUE);
    }

    private Map<Long, Integer> getAllAvailableIngredientsFor(List<PurchasableItem> purchasables) {
        return getAllIngredientsWithAvailabilityAmount(getAllRequiredIngredients(purchasables));
    }

    private Map<Long, Integer> getAllIngredientsWithAvailabilityAmount(Map<Long, Integer> requiredIngredients) {
        return ingredientRepository.findAllById(requiredIngredients.keySet())
                .stream()
                .collect(Collectors.toMap(Ingredient::getId, Ingredient::getStock));
    }

    private Map<Long, Integer> getAllRequiredIngredients(List<PurchasableItem> purchasables) {
        Map<Long, Integer> requiredIngredients = new HashMap<>();

        for (PurchasableItem item : purchasables) {
            updateRequiredIngredientsWith(requiredIngredients, item);
        }

        return requiredIngredients;
    }

    private void updateRequiredIngredientsWith(Map<Long, Integer> requiredIngredients, PurchasableItem item) {
        Purchasable purchasable = purchasableRepository.findById(item.id())
                .orElseThrow(() -> new PurchasableNotFoundException("Purchasable cannot be added because it does not exist."));

        Map<Long, Integer> purchasableIngredients = purchasable.accept(new IngredientGetterVisitor(purchasableRepository));

        addAllIngredientsFrom(requiredIngredients, purchasableIngredients, item.amount());
    }

    private boolean isOneIngredientNotAvailable(Map<Long, Integer> requiredIngredients, List<Ingredient> ingredients) {
        return ingredients.stream()
                .anyMatch(ingredient -> ingredient.getStock() < requiredIngredients.getOrDefault(ingredient.getId(), ingredient.getStock() - 1));
    }

    private void addAllIngredientsFrom(Map<Long, Integer> requiredIngredients, Map<Long, Integer> purchasableIngredients, Integer itemAmount) {
        for (Map.Entry<Long, Integer> ingredient : purchasableIngredients.entrySet()) {
            Integer newAmount = requiredIngredients.getOrDefault(ingredient.getKey(), 0) + ingredient.getValue() * itemAmount;
            requiredIngredients.put(ingredient.getKey(), newAmount);
        }
    }

    private int computeAndConsumeAvailableQuantity(Map<Long, Integer> requiredIngredients, Map<Long, Integer> ingredientStocks, int requestedAmount) {
        int availablePurchasableAmount = 0;

        while (availablePurchasableAmount < requestedAmount) {
            if (notEnoughIngredientsToMake(requiredIngredients, ingredientStocks)) {
                break;
            }

            availablePurchasableAmount++;
            consumeIngredientsForPurchasable(requiredIngredients, ingredientStocks);
        }

        return availablePurchasableAmount;
    }

    private boolean notEnoughIngredientsToMake(Map<Long, Integer> requiredIngredients, Map<Long, Integer> ingredientStocks) {
        for (Map.Entry<Long, Integer> required : requiredIngredients.entrySet()) {
            Integer availableAmount = ingredientStocks.get(required.getKey());

            if (availableAmount < required.getValue()) {
                return true;
            }
        }

        return false;
    }

    private void consumeIngredientsForPurchasable(Map<Long, Integer> requiredIngredients, Map<Long, Integer> ingredientStocks) {
        requiredIngredients.forEach((id, amount) ->
                ingredientStocks.put(id, ingredientStocks.get(id) - amount)
        );
    }
}

