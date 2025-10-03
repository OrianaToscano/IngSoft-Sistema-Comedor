package ar.uba.fi.ingsoft1.buffet.purchasables.combos;

import lombok.NonNull;

import java.util.Map;

public record ComboCreateDTO(
        @NonNull String name,
        @NonNull String category,
        @NonNull String description,
        @NonNull float price,
        @NonNull Map<Long, Integer> products
) {
    public Combo asCombo() {
        return new Combo(name, description, category, products, price);
    }
}
