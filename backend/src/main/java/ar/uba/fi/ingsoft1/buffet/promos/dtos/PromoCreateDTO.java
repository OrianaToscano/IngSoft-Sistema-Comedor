package ar.uba.fi.ingsoft1.buffet.promos.dtos;

import ar.uba.fi.ingsoft1.buffet.promos.actions.ActionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.ConditionDTO;
import lombok.NonNull;

import java.util.List;

public record PromoCreateDTO(
        String name,
        String description,
        List<ConditionDTO> conditions,
        List<ActionDTO> actions
) {
}
