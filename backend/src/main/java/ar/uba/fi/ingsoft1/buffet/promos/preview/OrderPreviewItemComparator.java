package ar.uba.fi.ingsoft1.buffet.promos.preview;

import ar.uba.fi.ingsoft1.buffet.purchasables.dtos.PurchasableDTO;

import java.util.Comparator;

// todo: chequear si quedó deprecado
public class OrderPreviewItemComparator implements Comparator<OrderPreviewItem> {

    private OrderPreview order;

    public OrderPreviewItemComparator(OrderPreview orderPreview) {
        order = orderPreview;
    }

    @Override
    public int compare(OrderPreviewItem a, OrderPreviewItem b) {
        // -1 if a <  b
        //  0 if a == b
        //  1 if a >  b

        // returns most expensive first

        PurchasableDTO purchasableA = order.getPurchasableById(a.getId());
        PurchasableDTO purchasableB = order.getPurchasableById(b.getId());

        float result = purchasableB.price() - purchasableA.price();

        if (result == 0) return 0;

        if (result < 0) {
            return -1;
        }
        return 1;

    }

}
