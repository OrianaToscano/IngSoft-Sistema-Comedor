package ar.uba.fi.ingsoft1.buffet.promos.factories.interfaces;

import ar.uba.fi.ingsoft1.buffet.orders.dtos.OrderCreateDTO;
import ar.uba.fi.ingsoft1.buffet.promos.preview.OrderPreview;

public interface OrderPreviewFactory {
    OrderPreview createFrom(OrderCreateDTO dto, String username, String paymentMethod);
}
