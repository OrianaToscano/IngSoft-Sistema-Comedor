package ar.uba.fi.ingsoft1.buffet.promos.dtos;

import ar.uba.fi.ingsoft1.buffet.orders.dtos.OrderCreateDTO;
import lombok.NonNull;

import java.util.List;

public record PromoApplyDTO(
        @NonNull OrderCreateDTO order,
        List<Long> promoIds
) {
}
