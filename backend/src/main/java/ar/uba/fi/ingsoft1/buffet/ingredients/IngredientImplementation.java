package ar.uba.fi.ingsoft1.buffet.ingredients;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class IngredientImplementation implements Ingredient {

    @Id
    @GeneratedValue
    private Long id;

    private final String name;

    private int stock;

    private final String unit;

    private final int minimumStock;

    public IngredientImplementation(String name, int stock, String unit, int minimumStock) {
        this.name = name;
        this.unit = unit;
        this.minimumStock = minimumStock;
        this.stock = stock;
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
    public int getStock() {
        return 0;
    }

    @Override
    public void setStock(int newStock) {

    }

    @Override
    public boolean hasActiveRelationships() {
        return false;
    }

    @Override
    public String getUnit() {
        return "";
    }

    @Override
    public int getMinimumStock() {
        return 0;
    }
}
