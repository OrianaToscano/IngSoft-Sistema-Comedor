package ar.uba.fi.ingsoft1.buffet.purchasables.dtos;

import ar.uba.fi.ingsoft1.buffet.purchasables.Purchasable;

public record PurchasableDTO(
        Long id,
        String name,
        String description,
        String category,
        Float price,
        Boolean available
) {
    public PurchasableDTO(Purchasable purchasable) {
        this(purchasable.getId(), purchasable.getName(), purchasable.getDescription(), purchasable.getCategory(), purchasable.getPrice(), true);
    }
}
