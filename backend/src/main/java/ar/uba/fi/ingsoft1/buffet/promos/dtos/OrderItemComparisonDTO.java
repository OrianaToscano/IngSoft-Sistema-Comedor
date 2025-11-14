package ar.uba.fi.ingsoft1.buffet.promos.dtos;

import ar.uba.fi.ingsoft1.buffet.promos.preview.OrderPreviewItem;
import ar.uba.fi.ingsoft1.buffet.purchasables.dtos.PurchasableDTO;

public record OrderItemComparisonDTO(
        PurchasableDTO purchasableDTO,
        Integer currentAmount,
        Integer originalAmount,
        Float currentTotalPrice,
        Float originalTotalPrice
) {
    public OrderItemComparisonDTO(PurchasableDTO purchasableDTO, OrderPreviewItem orderPreviewItem) {
        this(
                purchasableDTO,
                orderPreviewItem.getAmount(),
                orderPreviewItem.getOriginalAmount(),
                orderPreviewItem.getTotalPrice(),
                purchasableDTO.price()
        );
    }
}
