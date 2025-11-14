package ar.uba.fi.ingsoft1.buffet.promos.conditions.types.buy.category;

import ar.uba.fi.ingsoft1.buffet.promos.conditions.Condition;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.ConditionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.ConditionDtoMapper;
import org.springframework.stereotype.Component;

@Component
public class BuyCategoryConditionMapper implements ConditionDtoMapper {

    @Override
    public Class<? extends ConditionDTO> supportedDtoClass() {
        return BuyCategoryConditionDTO.class;
    }

    @Override
    public Condition toEntity(ConditionDTO data) {
        BuyCategoryConditionDTO dto = (BuyCategoryConditionDTO) data;

        return new BuyCategoryCondition(dto);
    }
}
