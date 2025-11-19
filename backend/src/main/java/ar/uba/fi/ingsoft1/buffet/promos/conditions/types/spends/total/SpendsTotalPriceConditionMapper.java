package ar.uba.fi.ingsoft1.buffet.promos.conditions.types.spends.total;

import ar.uba.fi.ingsoft1.buffet.promos.conditions.Condition;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.ConditionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.ConditionDtoMapper;
import org.springframework.stereotype.Component;

@Component
public class SpendsTotalPriceConditionMapper implements ConditionDtoMapper {

    @Override
    public Class<? extends ConditionDTO> supportedDtoClass() {
        return SpendsTotalPriceConditionDTO.class;
    }

    @Override
    public Condition toEntity(ConditionDTO data) {
        SpendsTotalPriceConditionDTO dto = (SpendsTotalPriceConditionDTO) data;

        return new SpendsTotalPriceCondition(dto);
    }
}
