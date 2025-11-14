package ar.uba.fi.ingsoft1.buffet.promos.conditions.types.buy.purchasable;

import ar.uba.fi.ingsoft1.buffet.promos.conditions.Condition;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.ConditionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.ConditionDtoMapper;
import org.springframework.stereotype.Component;

@Component
public class BuyPurchasableConditionMapper implements ConditionDtoMapper {

    @Override
    public Class<? extends ConditionDTO> supportedDtoClass() {
        return BuyPurchasableConditionDTO.class;
    }

    @Override
    public Condition toEntity(ConditionDTO data) {
        BuyPurchasableConditionDTO dto = (BuyPurchasableConditionDTO) data;

        return new BuyPurchasableCondition(dto);
    }
}
