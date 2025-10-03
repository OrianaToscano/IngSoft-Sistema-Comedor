package ar.uba.fi.ingsoft1.buffet.purchasables.dtos;

import ar.uba.fi.ingsoft1.buffet.purchasables.Purchasable;

import java.util.Optional;

public record PurchasableUpdateDTO(
        Optional<Float> newPrice
) {
    public Purchasable applyTo(Purchasable purchasable) {
        newPrice.ifPresent(purchasable::setPrice);
        return purchasable;
    }
}
