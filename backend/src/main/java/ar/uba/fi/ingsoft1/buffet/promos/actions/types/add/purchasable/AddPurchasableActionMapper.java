package ar.uba.fi.ingsoft1.buffet.promos.actions.types.add.purchasable;

import ar.uba.fi.ingsoft1.buffet.promos.actions.Action;
import ar.uba.fi.ingsoft1.buffet.promos.actions.ActionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.actions.ActionDtoMapper;
import ar.uba.fi.ingsoft1.buffet.promos.actions.types.discount.total.TotalDiscountAction;
import ar.uba.fi.ingsoft1.buffet.promos.actions.types.discount.total.TotalDiscountActionDTO;
import org.springframework.stereotype.Component;

@Component
public class AddPurchasableActionMapper implements ActionDtoMapper {

    @Override
    public Class<? extends ActionDTO> supportedDtoClass() {
        return AddPurchasableActionDTO.class;
    }

    @Override
    public Action toEntity(ActionDTO dto) {
        AddPurchasableActionDTO concreteDto = (AddPurchasableActionDTO) dto;

        return new AddPurchasableAction(concreteDto);
    }
}
