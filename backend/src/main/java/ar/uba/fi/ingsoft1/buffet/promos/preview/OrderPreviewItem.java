package ar.uba.fi.ingsoft1.buffet.promos.preview;

import ar.uba.fi.ingsoft1.buffet.orders.Order;
import ar.uba.fi.ingsoft1.buffet.stock.PurchasableItem;

import java.util.List;

public class OrderPreviewItem {
    private PurchasableItem purchasableItem;
    private Float price;

    private OrderPreviewItem(PurchasableItem purchasableItem, Float purchasablePrice) {
        this.purchasableItem = new PurchasableItem(purchasableItem.id(), purchasableItem.name(), 1);
        this.price = purchasablePrice;
    }

    public List<OrderPreviewItem> cast(List<PurchasableItem> purchasableItems) {
        List<OrderPreviewItem> items = List.of();

        /* TODO
        *   for loop para iterar los purchasables e ir agregando a los precios
        *   Para eso necesitaria saber los precios -> necesito q alguien llame al servicio -> PROMO
        * */

        for (PurchasableItem purchasableItem : purchasableItems) {
            float PurchasablePrice = 0F; // TODO encontrar manera de q el precio sea el posta
            for (int i = 0; i < purchasableItem.amount(); i++) {
                items.add(new OrderPreviewItem(purchasableItem, price));
            }
        }


        return items;
    }


}
