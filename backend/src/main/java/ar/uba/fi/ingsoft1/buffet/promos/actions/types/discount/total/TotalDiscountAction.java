package ar.uba.fi.ingsoft1.buffet.promos.actions.types.discount.total;

import ar.uba.fi.ingsoft1.buffet.promos.actions.Action;
import ar.uba.fi.ingsoft1.buffet.promos.enums.DiscountTypes;
import ar.uba.fi.ingsoft1.buffet.promos.preview.OrderPreview;
import jakarta.persistence.Entity;
import lombok.NoArgsConstructor;

@Entity
@NoArgsConstructor
public class TotalDiscountAction extends Action {
    private DiscountTypes discountType;
    private Integer discountValue;

    public TotalDiscountAction(TotalDiscountActionDTO dto) {
        discountType = DiscountTypes.valueOf(dto.getDiscountType());
        if (discountType.equals(DiscountTypes.FIXED)) { discountValue = Math.abs(dto.getDiscountValue()); }
        else { discountValue = Math.abs(dto.getDiscountValue()) % 101; }
    }

    @Override
    public void apply(OrderPreview orderPreview) {
        switch (discountType) {
            case DiscountTypes.FIXED:
                applyFixed(orderPreview);
                break;
            case DiscountTypes.PERCENTAGE:
                applyPercentage(orderPreview);
                break;
        }
    }

    private void applyPercentage(OrderPreview orderPreview) {
        float currentTotal = orderPreview.getTotal();
        float newTotal = currentTotal - (currentTotal/100) * discountValue;

        orderPreview.setTotal(newTotal);
    }

    private void applyFixed(OrderPreview orderPreview) {
        float newTotal = orderPreview.getTotal() - discountValue;
        if (newTotal < 0F) {
            newTotal = 0F;
        }

        orderPreview.setTotal(newTotal);
    }
}
