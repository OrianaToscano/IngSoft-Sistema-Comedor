package ar.uba.fi.ingsoft1.buffet.promos.actions.types.discount.purchasable;

import ar.uba.fi.ingsoft1.buffet.promos.actions.Action;
import ar.uba.fi.ingsoft1.buffet.promos.actions.types.discount.DiscountApplier;
import ar.uba.fi.ingsoft1.buffet.promos.enums.DiscountType;
import ar.uba.fi.ingsoft1.buffet.promos.preview.OrderPreview;
import ar.uba.fi.ingsoft1.buffet.promos.preview.OrderPreviewItem;
import jakarta.persistence.Entity;
import lombok.NoArgsConstructor;

@Entity
@NoArgsConstructor
public class PurchasableDiscountAction extends Action {
    private Long purchasableId;
    private Integer amount;
    private DiscountType discountType;
    private Integer discountValue;

    public PurchasableDiscountAction(PurchasableDiscountActionDTO dto) {
        purchasableId = dto.getPurchasableId();
        if (dto.getAmount() != null) { amount = Math.abs(dto.getAmount()); }

        discountType = DiscountType.valueOf(dto.getDiscountType());
        if (discountType.equals(DiscountType.FIXED)) { discountValue = Math.abs(dto.getDiscountValue()); }
        else { discountValue = Math.abs(dto.getDiscountValue()) % 101; }
    }

    @Override
    public void apply(OrderPreview orderPreview) {
        switch (discountType) {
            case DiscountType.FIXED:
                applyFixed(orderPreview);
                break;
            case DiscountType.PERCENTAGE:
                applyPercentage(orderPreview);
                break;
        }
    }

    private void applyPercentage(OrderPreview orderPreview) {
        OrderPreviewItem itemToDiscount = findItem(orderPreview);

        if (itemToDiscount == null) return;

        float unitPrice = orderPreview.getPurchasablePriceById(itemToDiscount.getId());

        int actualAmountToDiscount = Math.min(amount, itemToDiscount.getAmount());

        float totalToDiscountPerUnit = unitPrice * (discountValue / 100F);

        float totalToDiscount = totalToDiscountPerUnit * actualAmountToDiscount;

        DiscountApplier applier = new DiscountApplier(orderPreview);

        applier.applyDiscount(itemToDiscount, totalToDiscount);
    }

    private void applyFixed(OrderPreview orderPreview) {
        OrderPreviewItem itemToDiscount = findItem(orderPreview);

        if (itemToDiscount == null) return;

        float totalToDiscount = discountValue * amount;

        DiscountApplier applier = new DiscountApplier(orderPreview);

        applier.applyDiscount(itemToDiscount, totalToDiscount);
    }


    private OrderPreviewItem findItem(OrderPreview orderPreview) {
        OrderPreviewItem itemToDiscount = null;

        for (OrderPreviewItem item : orderPreview.getItems()) {
            if (purchasableId.equals(item.getId())) {
                itemToDiscount = item;
                break;
            }
        }

        return itemToDiscount;
    }
}