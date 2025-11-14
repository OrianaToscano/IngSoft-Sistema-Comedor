package ar.uba.fi.ingsoft1.buffet.promos.actions;

import ar.uba.fi.ingsoft1.buffet.promos.conditions.Condition;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.ConditionDTO;

public interface ActionDtoMapper {

    Class<? extends ActionDTO> supportedDtoClass();

    Action toEntity(ActionDTO dto);
}
