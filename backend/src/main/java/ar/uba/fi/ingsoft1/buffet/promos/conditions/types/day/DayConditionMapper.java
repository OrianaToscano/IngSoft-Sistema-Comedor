package ar.uba.fi.ingsoft1.buffet.promos.conditions.types.day;

import ar.uba.fi.ingsoft1.buffet.promos.conditions.Condition;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.ConditionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.ConditionDtoMapper;
import org.springframework.stereotype.Component;

@Component
public class DayConditionMapper implements ConditionDtoMapper {

    @Override
    public Class<? extends ConditionDTO> supportedDtoClass() {
        return DayConditionDTO.class;
    }

    @Override
    public Condition toEntity(ConditionDTO data) {
         DayConditionDTO dto = (DayConditionDTO) data;

        return new DayCondition(dto);
    }
}
