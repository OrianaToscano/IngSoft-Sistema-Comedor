package ar.uba.fi.ingsoft1.buffet.purchasables.dtos;

import ar.uba.fi.ingsoft1.buffet.purchasables.Purchasable;

public record PurchasableDTO(
        Long id,
        String name,
        String description,
        String category,
        Float price,
        Integer available
) {
    public PurchasableDTO(Purchasable purchasable, int availableAmount) {
        this(purchasable.getId(), purchasable.getName(), purchasable.getDescription(), purchasable.getCategory(), purchasable.getPrice(), availableAmount);
    }
}
