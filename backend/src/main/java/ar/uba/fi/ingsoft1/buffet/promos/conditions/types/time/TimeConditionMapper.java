package ar.uba.fi.ingsoft1.buffet.promos.conditions.types.time;

import ar.uba.fi.ingsoft1.buffet.promos.conditions.Condition;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.ConditionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.ConditionDtoMapper;
import org.springframework.stereotype.Component;

@Component
public class TimeConditionMapper implements ConditionDtoMapper {

    @Override
    public Class<? extends ConditionDTO> supportedDtoClass() {
        return TimeConditionDTO.class;
    }

    @Override
    public Condition toEntity(ConditionDTO data) {
        TimeConditionDTO dto = (TimeConditionDTO) data;

        return new TimeCondition(dto);
    }
}
