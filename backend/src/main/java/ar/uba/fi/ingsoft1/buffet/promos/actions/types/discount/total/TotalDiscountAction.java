package ar.uba.fi.ingsoft1.buffet.promos.actions.types.discount.total;

import ar.uba.fi.ingsoft1.buffet.promos.actions.Action;
import ar.uba.fi.ingsoft1.buffet.promos.preview.OrderPreview;
import jakarta.persistence.Entity;

@Entity
public class TotalDiscountAction extends Action {
    private String discountType;
    private Integer discountValue;

    public TotalDiscountAction(TotalDiscountActionDTO dto) {
        // TODO cambiar si uso enums
        discountType = dto.getDiscountType();
        discountValue = dto.getDiscountValue();
    }

    @Override
    public void apply(OrderPreview orderPreview) {
        // TODO implementar metod considering discount type

        applyFixed(orderPreview);
    }

    private void applyFixed(OrderPreview orderPreview) {
        Float newTotal = orderPreview.getTotal() - discountValue;
        if (newTotal < 0F) {
            newTotal = 0F;
        }

        orderPreview.setTotal(newTotal);
    }
}
