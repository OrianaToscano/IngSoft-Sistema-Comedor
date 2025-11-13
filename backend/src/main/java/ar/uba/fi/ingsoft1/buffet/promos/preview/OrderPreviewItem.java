package ar.uba.fi.ingsoft1.buffet.promos.preview;

import ar.uba.fi.ingsoft1.buffet.orders.Order;
import ar.uba.fi.ingsoft1.buffet.purchasables.dtos.PurchasableDTO;
import ar.uba.fi.ingsoft1.buffet.stock.PurchasableItem;

import java.util.List;

public class OrderPreviewItem {
    private PurchasableDTO purchasableDTO;
    private Float price;

    public OrderPreviewItem(PurchasableDTO purchasableDTO, Float purchasablePrice) {
        this.purchasableDTO = purchasableDTO;
        this.price = purchasablePrice;
    }

    public Float getPrice() {
        return price;
    }

    public Long getId() {
        return purchasableDTO.id();
    }

    public String getName() {
        return purchasableDTO.name();
    }
}
