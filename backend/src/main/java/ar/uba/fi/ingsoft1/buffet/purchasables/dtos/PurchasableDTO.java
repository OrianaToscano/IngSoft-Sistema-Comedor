package ar.uba.fi.ingsoft1.buffet.purchasables.dtos;

import ar.uba.fi.ingsoft1.buffet.purchasables.Purchasable;

public record PurchasableDTO(
        long id,
        String name,
        float price,
        String description,
        String category
) {
    public PurchasableDTO(Purchasable purchasable) {
        this(purchasable.getId(), purchasable.getName(), purchasable.getPrice(), purchasable.getDescription(), purchasable.getCategory());
    }
}
