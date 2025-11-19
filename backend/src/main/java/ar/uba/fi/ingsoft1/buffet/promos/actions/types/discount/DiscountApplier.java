package ar.uba.fi.ingsoft1.buffet.promos.actions.types.discount;

import ar.uba.fi.ingsoft1.buffet.promos.preview.OrderPreview;
import ar.uba.fi.ingsoft1.buffet.promos.preview.OrderPreviewItem;

public class DiscountApplier {
    private OrderPreview orderPreview;

    public DiscountApplier(OrderPreview preview) {
        orderPreview = preview;
    }

    public void applyDiscount(OrderPreviewItem itemToDiscount, float totalToDiscount) {

        float currentItemPrice = itemToDiscount.getTotalPrice();
        if (currentItemPrice <= totalToDiscount) {
            totalToDiscount = currentItemPrice;
        }

        itemToDiscount.setPrice(currentItemPrice - totalToDiscount);

        float currentTotalPrice = orderPreview.getTotal();
        if (currentTotalPrice <= totalToDiscount) {
            totalToDiscount = currentTotalPrice;
        }

        orderPreview.setTotal(currentTotalPrice - totalToDiscount);
    }
}
