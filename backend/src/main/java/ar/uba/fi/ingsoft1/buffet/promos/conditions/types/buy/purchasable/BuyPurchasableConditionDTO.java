package ar.uba.fi.ingsoft1.buffet.promos.conditions.types.buy.purchasable;

import ar.uba.fi.ingsoft1.buffet.promos.conditions.ConditionDTO;

public class BuyPurchasableConditionDTO extends ConditionDTO {
    private Long purchasableId;
    private String operator;
    private Integer amount;
    private Float spends;

    public Long getPurchasableId() {
        return purchasableId;
    }

    public String getOperator() {
        return operator;
    }

    public Integer getAmount() {
        return amount;
    }

    public Float getSpends() {
        return spends;
    }
}
