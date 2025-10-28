package ar.uba.fi.ingsoft1.buffet.purchasables;

import ar.uba.fi.ingsoft1.buffet.purchasables.combos.Combo;
import ar.uba.fi.ingsoft1.buffet.purchasables.products.Product;

public interface PurchasableVisitor<T> {
    T visit(Product product);
    T visit(Combo combo);
}
