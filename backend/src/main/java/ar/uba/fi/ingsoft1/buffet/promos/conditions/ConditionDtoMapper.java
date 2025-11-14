package ar.uba.fi.ingsoft1.buffet.promos.conditions;

import ar.uba.fi.ingsoft1.buffet.promos.dtos.PromoCreateDTO;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.ConditionDTO;

public interface ConditionDtoMapper {

    Class<? extends ConditionDTO> supportedDtoClass();

    Condition toEntity(ConditionDTO dto);
}
