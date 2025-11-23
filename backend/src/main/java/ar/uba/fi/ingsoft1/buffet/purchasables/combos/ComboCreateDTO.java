package ar.uba.fi.ingsoft1.buffet.purchasables.combos;

import lombok.NonNull;

import java.util.Map;

public record ComboCreateDTO(
        @NonNull String name,
        String description,
        String category,
        @NonNull Float price,
        @NonNull String photoUrl,
        @NonNull Map<Long, Integer> products
) {
    public Combo asCombo() {
        return new Combo(name, description, category, price, photoUrl, products);
    }
}