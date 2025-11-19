package ar.uba.fi.ingsoft1.buffet.promos.conditions.types.user.role;

import ar.uba.fi.ingsoft1.buffet.promos.conditions.Condition;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.ConditionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.ConditionDtoMapper;
import org.springframework.stereotype.Component;

@Component
public class UserRoleConditionMapper implements ConditionDtoMapper {

    @Override
    public Class<? extends ConditionDTO> supportedDtoClass() {
        return UserRoleConditionDTO.class;
    }

    @Override
    public Condition toEntity(ConditionDTO data) {
        UserRoleConditionDTO dto = (UserRoleConditionDTO) data;

        return new UserRoleCondition(dto);
    }
}
