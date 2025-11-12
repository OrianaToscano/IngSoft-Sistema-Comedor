package ar.uba.fi.ingsoft1.buffet.promos.conditions.types.buy.category;

import ar.uba.fi.ingsoft1.buffet.promos.conditions.ConditionDTO;

public class BuyCategoryConditionDTO extends ConditionDTO {
    private String category;
    private String operator;
    private Integer amount;
    private Integer spends;

    public String getCategory() {
        return this.category;
    }

    public String getOperator() {
        return operator;
    }

    public Integer getAmount() {
        return amount;
    }

    public Integer getSpends() {
        return spends;
    }
}
