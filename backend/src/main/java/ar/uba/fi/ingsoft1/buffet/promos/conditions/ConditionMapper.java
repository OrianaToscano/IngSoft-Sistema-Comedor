package ar.uba.fi.ingsoft1.buffet.promos.conditions;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class ConditionMapper {

    private final Map<Class<?>, ConditionDtoMapper> byDtoClass;

    public ConditionMapper(List<ConditionDtoMapper> mappers) {
        this.byDtoClass = mappers.stream()
                .collect(Collectors.toMap(ConditionDtoMapper::supportedDtoClass, Function.identity()));
    }

    public Condition toEntity(ConditionDTO dto) {
        if (dto == null) return null;

        ConditionDtoMapper mapper = byDtoClass.get(dto.getClass());
        if (mapper == null) {
            throw new IllegalArgumentException("Does not exist mapper for" + dto.getClass().getSimpleName());
        }

        return mapper.toEntity(dto);
    }
}
