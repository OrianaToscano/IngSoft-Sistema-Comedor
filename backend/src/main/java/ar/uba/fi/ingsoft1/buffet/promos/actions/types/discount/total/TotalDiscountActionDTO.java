package ar.uba.fi.ingsoft1.buffet.promos.actions.types.discount.total;

import ar.uba.fi.ingsoft1.buffet.promos.actions.ActionDTO;

public class TotalDiscountActionDTO extends ActionDTO {
    private String discountType;
    private Integer discountValue;

//    // TODO delete constructor, not needed
//    public TotalDiscountActionDTO(String discountType, int discountValue) {
//        this.discountType = discountType;
//        this.discountValue = discountValue;
//    }

    public String getDiscountType() {
        return discountType;
    }


    public Integer getDiscountValue() {
        return discountValue;
    }

}
