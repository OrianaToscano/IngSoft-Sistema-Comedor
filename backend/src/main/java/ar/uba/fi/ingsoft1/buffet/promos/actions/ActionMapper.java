package ar.uba.fi.ingsoft1.buffet.promos.actions;

import ar.uba.fi.ingsoft1.buffet.promos.conditions.Condition;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.ConditionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.ConditionDtoMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class ActionMapper {

    private final Map<Class<?>, ActionDtoMapper> byDtoClass;

    public ActionMapper(List<ActionDtoMapper> mappers) {
        this.byDtoClass = mappers.stream()
                .collect(Collectors.toMap(ActionDtoMapper::supportedDtoClass, Function.identity()));
    }

    public Action toEntity(ActionDTO dto) {
        if (dto == null) return null;

        ActionDtoMapper mapper = byDtoClass.get(dto.getClass());
        if (mapper == null) {
            throw new IllegalArgumentException("Does not exist mapper for" + dto.getClass().getSimpleName());
        }

        return mapper.toEntity(dto);
    }
}
