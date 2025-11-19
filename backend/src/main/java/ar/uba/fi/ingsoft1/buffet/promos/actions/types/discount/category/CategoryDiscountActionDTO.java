package ar.uba.fi.ingsoft1.buffet.promos.actions.types.discount.category;

import ar.uba.fi.ingsoft1.buffet.promos.actions.ActionDTO;

public class CategoryDiscountActionDTO extends ActionDTO {
    private String category;
    private Integer amount;
    private String discountType;
    private Integer discountValue;

    public String getCategory() {
        return category;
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
