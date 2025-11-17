package ar.uba.fi.ingsoft1.buffet.promos.preview;

import ar.uba.fi.ingsoft1.buffet.stock.PurchasableItem;

public class OrderPreviewItem {
    private PurchasableItem purchasableItem;
    private Integer originalAmount;
    private Integer amount;
    private Float TotalPrice;

    public OrderPreviewItem(PurchasableItem purchasableItem, Float purchasablePrice) {
        this.purchasableItem = purchasableItem;
        this.TotalPrice = purchasablePrice;
        this.amount = purchasableItem.amount();
        this.originalAmount = 0;
    }

    public PurchasableItem toPurchasableItem() {
        return new PurchasableItem(this.getId(), this.getName(), this.getAmount());
    }

    public Float getTotalPrice() {
        return TotalPrice;
    }

    public void setPrice(Float newPrice) {
        this.TotalPrice = newPrice;
    }

    public Long getId() {
        return purchasableItem.id();
    }

    public String getName() {
        return purchasableItem.name();
    }

    public Integer getAmount() {
        return amount;
    }

    public void setAmount(Integer amount) {
        this.amount = amount;
    }

    public Integer getOriginalAmount() {
        return this.originalAmount;
    }

    public void setOriginalAmount(Integer originalAmount) {
        this.originalAmount = originalAmount;
    }
}

// order preview item attr original amount (si final chau).
// en constructor, seteo como 0
// agrego seter de original amount
// en builder de order preview, en add item ademas de agregar el item a la lista de items, tiene que setear original amount al item que estoy seteando
// tiro new a una variable, setea amount y agrega