package ar.uba.fi.ingsoft1.buffet.promos.dtos;

import lombok.NonNull;

import java.util.List;

public record PromosAppliedResultDTO(
        @NonNull OrderComparisonDTO order,
        @NonNull List<PromoShowDTO> promosNotApplied
        ) {
}
