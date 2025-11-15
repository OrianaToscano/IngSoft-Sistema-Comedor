package ar.uba.fi.ingsoft1.buffet.promos.actions.types.discount.purchasable;

import ar.uba.fi.ingsoft1.buffet.promos.actions.Action;
import ar.uba.fi.ingsoft1.buffet.promos.actions.ActionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.actions.ActionDtoMapper;
import ar.uba.fi.ingsoft1.buffet.promos.actions.types.discount.category.CategoryDiscountAction;
import ar.uba.fi.ingsoft1.buffet.promos.actions.types.discount.category.CategoryDiscountActionDTO;
import org.springframework.stereotype.Component;

@Component
public class PurchasableDiscountActionMapper implements ActionDtoMapper {

    @Override
    public Class<? extends ActionDTO> supportedDtoClass() {
        return PurchasableDiscountActionDTO.class;
    }

    @Override
    public Action toEntity(ActionDTO dto) {
        PurchasableDiscountActionDTO concreteDto = (PurchasableDiscountActionDTO) dto;

        return new PurchasableDiscountAction(concreteDto);
    }
}
