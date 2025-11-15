package ar.uba.fi.ingsoft1.buffet.promos.conditions.types.spends.total;

import ar.uba.fi.ingsoft1.buffet.promos.conditions.ConditionDTO;

public class SpendsTotalPriceConditionDTO extends ConditionDTO {
    private String operator;
    private Float spends;

    public String getOperator() {
        return operator;
    }

    public Float getSpends() {
        return spends;
    }
}
