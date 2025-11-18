package ar.uba.fi.ingsoft1.buffet.orders.notifications;

import ar.uba.fi.ingsoft1.buffet.orders.Order;

public record OrderStateChangeEvent(
        Order order
) {
}
