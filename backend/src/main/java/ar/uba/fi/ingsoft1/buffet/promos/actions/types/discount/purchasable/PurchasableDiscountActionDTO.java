package ar.uba.fi.ingsoft1.buffet.promos.actions.types.discount.purchasable;

import ar.uba.fi.ingsoft1.buffet.promos.actions.ActionDTO;

public class PurchasableDiscountActionDTO extends ActionDTO {
    private Long purchasableId;
    private Integer amount;
    private String discountType;
    private Integer discountValue;

    public Long getPurchasableId() {
        return purchasableId;
    }

    public Integer getAmount() {
        return amount;
    }

    public String getDiscountType() {
        return discountType;
    }

    public Integer getDiscountValue() {
        return discountValue;
    }
}
