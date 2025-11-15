package ar.uba.fi.ingsoft1.buffet.promos.conditions.types.user.mail;

import ar.uba.fi.ingsoft1.buffet.promos.conditions.Condition;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.ConditionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.ConditionDtoMapper;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.types.spends.total.SpendsTotalPriceCondition;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.types.spends.total.SpendsTotalPriceConditionDTO;
import org.springframework.stereotype.Component;

@Component
public class UserMailConditionMapper implements ConditionDtoMapper {

    @Override
    public Class<? extends ConditionDTO> supportedDtoClass() {
        return UserMailConditionDTO .class;
    }

    @Override
    public Condition toEntity(ConditionDTO data) {
        UserMailConditionDTO  dto = (UserMailConditionDTO ) data;

        return new UserMailCondition (dto);
    }
}
