package ar.uba.fi.ingsoft1.buffet.stock;

import ar.uba.fi.ingsoft1.buffet.purchasables.Purchasable;

public interface StockPurchasableService {
    int purchasableAvailabilityAmount(Purchasable purchasable);
}
