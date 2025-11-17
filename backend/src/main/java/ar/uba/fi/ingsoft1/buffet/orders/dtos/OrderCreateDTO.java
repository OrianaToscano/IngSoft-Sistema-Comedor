package ar.uba.fi.ingsoft1.buffet.orders.dtos;

import ar.uba.fi.ingsoft1.buffet.stock.PurchasableItem;
import lombok.NonNull;

import java.util.List;

public record OrderCreateDTO(
        List<PurchasableItem> purchasables,
        @NonNull Float total,
        @NonNull String paymentMethod
) {
}
