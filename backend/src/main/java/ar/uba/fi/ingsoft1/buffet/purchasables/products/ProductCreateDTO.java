package ar.uba.fi.ingsoft1.buffet.purchasables.products;

import lombok.NonNull;

import java.util.Map;

public record ProductCreateDTO(
        @NonNull String name,
        String descrption,
        String category,
        @NonNull Float price,
        @NonNull Map<Long, Integer> ingredients
) {
    public Product asProduct() {
        return new Product(name, descrption, category, price, ingredients);
    }
}
