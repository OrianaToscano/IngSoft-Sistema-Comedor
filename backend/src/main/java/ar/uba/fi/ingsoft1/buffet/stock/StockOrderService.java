package ar.uba.fi.ingsoft1.buffet.stock;

import java.util.List;

public interface StockOrderService {
    void validateThereIsEnoughStock(List<PurchasableItem> purchasables);

    List<PurchasableItem> getPurchasablesWithNotEnoughIngredients(List<PurchasableItem> purchasables);

    void discountStockFromIngredients(List<PurchasableItem> purchasables);
}
