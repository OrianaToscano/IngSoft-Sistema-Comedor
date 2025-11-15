package ar.uba.fi.ingsoft1.buffet.promos.actions.types.discount.category;

import ar.uba.fi.ingsoft1.buffet.promos.actions.Action;
import ar.uba.fi.ingsoft1.buffet.promos.actions.ActionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.actions.ActionDtoMapper;
import ar.uba.fi.ingsoft1.buffet.promos.actions.types.discount.total.TotalDiscountAction;
import ar.uba.fi.ingsoft1.buffet.promos.actions.types.discount.total.TotalDiscountActionDTO;
import org.springframework.stereotype.Component;

@Component
public class CategoryDiscountActionMapper implements ActionDtoMapper {

    @Override
    public Class<? extends ActionDTO> supportedDtoClass() {
        return CategoryDiscountActionDTO.class;
    }

    @Override
    public Action toEntity(ActionDTO dto) {
        CategoryDiscountActionDTO concreteDto = (CategoryDiscountActionDTO) dto;

        return new CategoryDiscountAction(concreteDto);
    }
}
