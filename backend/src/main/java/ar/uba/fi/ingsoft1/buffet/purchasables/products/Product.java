package ar.uba.fi.ingsoft1.buffet.purchasables.products;

import ar.uba.fi.ingsoft1.buffet.purchasables.Purchasable;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

import java.util.Map;

public class Product implements Purchasable {


    @Id
    @GeneratedValue
    private Long id;

    private final String name;

    private final String description;

    private float price;

    private final String category;

    private final Map<Long, Integer> ingredients;

    public Product(String name, String description, String category, Map<Long, Integer> ingredients, float price) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.ingredients = ingredients;
        this.price = price;
    }

    @Override
    public void setPrice(float newPrice) {
        price = newPrice;
    }

    @Override
    public boolean hasActiveRelationships() {
        return false;
    }

    @Override
    public long getId() {
        return 0;
    }

    @Override
    public String getName() {
        return "";
    }

    @Override
    public String getDescription() {
        return "";
    }

    @Override
    public boolean isAvailable() {
        return false;
    }

    @Override
    public String getCategory() {
        return "";
    }

    @Override
    public float getPrice() {
        return 0;
    }
}
