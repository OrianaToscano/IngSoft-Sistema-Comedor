package ar.uba.fi.ingsoft1.buffet.purchasables;

public interface Purchasable {
    long getId();

    String getName();

    String getDescription();

    boolean isAvailable();

    String getCategory();

    float getPrice();

    void setPrice(float newPrice);

    boolean hasActiveRelationships();
}