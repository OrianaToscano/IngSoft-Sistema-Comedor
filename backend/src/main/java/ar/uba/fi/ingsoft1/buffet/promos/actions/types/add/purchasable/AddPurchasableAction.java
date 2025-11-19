package ar.uba.fi.ingsoft1.buffet.promos.actions.types.add.purchasable;

import ar.uba.fi.ingsoft1.buffet.promos.actions.Action;
import ar.uba.fi.ingsoft1.buffet.promos.enums.DiscountType;
import ar.uba.fi.ingsoft1.buffet.promos.preview.OrderPreview;
import jakarta.persistence.Entity;
import lombok.NoArgsConstructor;

@Entity
@NoArgsConstructor
public class AddPurchasableAction extends Action {
    private Long purchasableId;
    private Integer amount;
    private DiscountType discountType;
    private Integer discountValue;

    public AddPurchasableAction(AddPurchasableActionDTO dto) {
        purchasableId = dto.getPurchasableId();
        if (dto.getAmount() != null) { amount = Math.abs(dto.getAmount()); }

        discountType = DiscountType.valueOf(dto.getDiscountType());
        if (discountType.equals(DiscountType.FIXED)) { discountValue = Math.abs(dto.getDiscountValue()); }
        else { discountValue = Math.abs(dto.getDiscountValue()) % 101; }
    }

    @Override
    public void apply(OrderPreview orderPreview) {
        float newPrice = orderPreview.getPurchasablePriceById(purchasableId);

        switch (discountType) {
            case DiscountType.FIXED:
                newPrice = getFixedPrice(orderPreview);
                break;
            case DiscountType.PERCENTAGE:
                newPrice = getPercentagePrice(orderPreview);
                break;
        }

        orderPreview.addPurchasableById(purchasableId, newPrice, amount);
    }

    private Float getPercentagePrice(OrderPreview orderPreview) {
        float purchasableUnitPrice = orderPreview.getPurchasablePriceById(purchasableId);

        float discount = (purchasableUnitPrice/100) * discountValue;
        return purchasableUnitPrice - discount;
    }

    private Float getFixedPrice(OrderPreview orderPreview) {
        float purchasableUnitPrice = orderPreview.getPurchasablePriceById(purchasableId);
        float newPurchasablesPrice = purchasableUnitPrice*amount - discountValue;

        if (newPurchasablesPrice < 0F) {
            newPurchasablesPrice = 0F;
        }

        float newUnitPrice = newPurchasablesPrice/amount;

        return newUnitPrice;
    }


}
