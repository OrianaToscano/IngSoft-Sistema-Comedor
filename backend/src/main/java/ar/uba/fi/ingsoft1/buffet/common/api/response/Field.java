package ar.uba.fi.ingsoft1.buffet.common.api.response;

import lombok.NonNull;

public record Field(
        @NonNull String name,
        @NonNull Object value
) {
}
