package ar.uba.fi.ingsoft1.buffet.promos.dtos;

import ar.uba.fi.ingsoft1.buffet.orders.dtos.OrderCreateDTO;
import ar.uba.fi.ingsoft1.buffet.promos.preview.OrderPreview;
import ar.uba.fi.ingsoft1.buffet.purchasables.dtos.PurchasableDTO;

import java.util.List;

public record OrderComparisonDTO(
        OrderCreateDTO newOrder,
        Float newTotal,
        Float oldTotal,
        List<OrderItemComparisonDTO> items
) {
    public OrderComparisonDTO(OrderPreview orderPreview) {
        this(
                orderPreview.toOrderDTO(),
                orderPreview.getTotal(),
                orderPreview.getOriginalTotal(),
                orderPreview.getItems().stream()
                .map(item -> {
                    PurchasableDTO purchasableDTO = orderPreview.getPurchasableById(item.getId());
                    return new OrderItemComparisonDTO(purchasableDTO, item);
                })
                .toList()
        );
    }
}
