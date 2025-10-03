package ar.uba.fi.ingsoft1.buffet.purchasables.combos;

import ar.uba.fi.ingsoft1.buffet.purchasables.Purchasable;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;


@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Combo implements Purchasable {

    @Id
    @GeneratedValue
    private Long id;

    private final String name;

    private final String description;

    private float price;

    private final String category;

    private final Map<Long, Integer> products;

    public Combo(String name, String description, String category, Map<Long, Integer> products, float price) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.products = products;
        this.price = price;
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

    @Override
    public void setPrice(float newPrice) {
        price = newPrice;
    }

    @Override
    public boolean hasActiveRelationships() {
        return false;
    }
}
