package ar.uba.fi.ingsoft1.buffet.promos.conditions.types.payment;

import ar.uba.fi.ingsoft1.buffet.promos.conditions.Condition;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.ConditionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.ConditionDtoMapper;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.types.buy.purchasable.BuyPurchasableCondition;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.types.buy.purchasable.BuyPurchasableConditionDTO;
import org.springframework.stereotype.Component;

@Component
public class PaymentMethodConditionMapper implements ConditionDtoMapper {

    @Override
    public Class<? extends ConditionDTO> supportedDtoClass() {
        return PaymentMethodConditionDTO.class;
    }

    @Override
    public Condition toEntity(ConditionDTO data) {
        PaymentMethodConditionDTO dto = (PaymentMethodConditionDTO ) data;

        return new PaymentMethodCondition(dto);
    }
}
