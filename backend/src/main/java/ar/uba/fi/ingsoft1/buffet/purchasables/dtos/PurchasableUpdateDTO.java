package ar.uba.fi.ingsoft1.buffet.purchasables.dtos;

import java.util.Optional;

public record PurchasableUpdateDTO(
        Optional<Float> newPrice
) {
}