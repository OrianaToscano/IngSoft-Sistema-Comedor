package ar.uba.fi.ingsoft1.buffet.orders.dtos;

import ar.uba.fi.ingsoft1.buffet.orders.Order;
import ar.uba.fi.ingsoft1.buffet.orders.states.OrderStatus;
import ar.uba.fi.ingsoft1.buffet.stock.PurchasableItem;
import lombok.NonNull;

import java.time.LocalDateTime;
import java.util.List;

public record OrderDTO(
        @NonNull Long id,
        @NonNull OrderStatus state,
        @NonNull OrderUserDTO user,
        OrderUserDTO employee,
        @NonNull Float total,
        LocalDateTime acceptedAt,
        LocalDateTime completedAt,
        @NonNull List<PurchasableItem> purchasables
) {
    public OrderDTO(Order order, List<PurchasableItem> purchasables) {
        this(
                order.getId(),
                order.getStatus(),
                new OrderUserDTO(order.getUser()),
                order.getEmployee() != null ? new OrderUserDTO(order.getEmployee()) : null,
                order.getFinalPrice(),
                order.getAcceptedAt(),
                order.getCompletedAt(),
                purchasables
        );
    }
}
