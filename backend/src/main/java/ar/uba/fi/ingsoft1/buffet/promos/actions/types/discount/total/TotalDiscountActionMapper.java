package ar.uba.fi.ingsoft1.buffet.promos.actions.types.discount.total;

import ar.uba.fi.ingsoft1.buffet.promos.actions.Action;
import ar.uba.fi.ingsoft1.buffet.promos.actions.ActionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.actions.ActionDtoMapper;
import org.springframework.stereotype.Component;

@Component
public class TotalDiscountActionMapper implements ActionDtoMapper {

    @Override
    public Class<? extends ActionDTO> supportedDtoClass() {
        return TotalDiscountActionDTO.class;
    }

    @Override
    public Action toEntity(ActionDTO dto) {
        TotalDiscountActionDTO concreteDto = (TotalDiscountActionDTO) dto;

        return new TotalDiscountAction(concreteDto);
    }
}
