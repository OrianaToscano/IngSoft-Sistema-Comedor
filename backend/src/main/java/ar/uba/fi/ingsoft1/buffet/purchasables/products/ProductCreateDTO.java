package ar.uba.fi.ingsoft1.buffet.purchasables.products;

import lombok.NonNull;

import java.util.Map;

public record ProductCreateDTO(
        @NonNull String name,
        @NonNull String category,
        @NonNull String description,
        @NonNull float price,
        @NonNull Map<Long, Integer> ingredients
) {
    public Product asProduct() {
        return new Product(name, description, category, ingredients, price);
    }
}

