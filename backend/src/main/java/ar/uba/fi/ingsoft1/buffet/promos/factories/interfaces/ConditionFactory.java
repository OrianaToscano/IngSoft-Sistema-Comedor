package ar.uba.fi.ingsoft1.buffet.promos.factories.interfaces;

import ar.uba.fi.ingsoft1.buffet.promos.conditions.Condition;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.ConditionDTO;

import java.util.List;

public interface ConditionFactory {
    Condition buildConditions(List<ConditionDTO> conditions);
}
