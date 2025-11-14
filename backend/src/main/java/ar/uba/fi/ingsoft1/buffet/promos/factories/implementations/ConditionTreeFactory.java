package ar.uba.fi.ingsoft1.buffet.promos.factories.implementations;

import ar.uba.fi.ingsoft1.buffet.promos.conditions.Condition;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.ConditionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.ConditionMapper;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.types.AndCondition;
import ar.uba.fi.ingsoft1.buffet.promos.factories.interfaces.ConditionFactory;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ConditionTreeFactory implements ConditionFactory {

    private final ConditionMapper conditionMapper;

    public ConditionTreeFactory(ConditionMapper conditionMapper) {
        this.conditionMapper = conditionMapper;
    }

    @Override
    public Condition buildConditions(List<ConditionDTO> conditions) {
        if (conditions == null || conditions.isEmpty()) return null;
        if (conditions.size() == 1) {
            return conditionMapper.toEntity(conditions.get(0));
        }

        Condition accumulator = conditionMapper.toEntity(conditions.get(0));

        // generates AND(AND(cond[0], cond[1]), cond[2]) and so on
        for (int i = 1; i < conditions.size(); i++) {
            Condition next = conditionMapper.toEntity(conditions.get(i));
            AndCondition and = new AndCondition();
            and.setLeft(accumulator);
            and.setRight(next);
            accumulator = and;
        }
        return accumulator;
    }
}
