package ar.uba.fi.ingsoft1.buffet.ingredients;

public interface Ingredient {
    long getId();

    String getName();

    int getStock();

    void setStock(int newStock);

    boolean hasActiveRelationships();

    String getUnit();

    int getMinimumStock();
}
