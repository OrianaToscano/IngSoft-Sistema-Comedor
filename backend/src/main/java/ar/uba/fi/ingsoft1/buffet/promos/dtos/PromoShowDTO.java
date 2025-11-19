package ar.uba.fi.ingsoft1.buffet.promos.dtos;

import ar.uba.fi.ingsoft1.buffet.promos.Promo;
import lombok.NonNull;

import java.util.List;

public record PromoShowDTO(
        @NonNull Long id,
        String name,
        String description,
        boolean active
) {
    public PromoShowDTO(Promo promo) {
        this(
                promo.getId(),
                promo.getName(),
                promo.getDescription(),
                promo.isActive()
        );
    }
}
