package ar.uba.fi.ingsoft1.buffet.purchasables.combos;

import lombok.NonNull;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public record ComboCreateRequest(
        @NonNull String name,
        String description,
        String category,
        @NonNull Float price,
        @NonNull String photoUrl,
        @NonNull List<ProductAmount> products
) {
    public Map<Long, Integer> formatProductsAmount() {
        Map<Long, Integer> productsAmount = new HashMap<>();
        fillWithProductsData(productsAmount);

        return productsAmount;
    }

    private void fillWithProductsData(Map<Long, Integer> productsAmount) {
        for (ProductAmount product : products) {
            productsAmount.put(
                    product.productId(),
                    product.neededAmount());
        }
    }
}

