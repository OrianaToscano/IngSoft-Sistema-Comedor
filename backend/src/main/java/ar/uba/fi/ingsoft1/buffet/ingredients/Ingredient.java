package ar.uba.fi.ingsoft1.buffet.ingredients;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Ingredient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private int stock;

    private String unit;

    private int minimumStock;

    public Ingredient(String name, int stock, String unit, int minimumStock) {
        this.name = name;
        this.unit = unit;
        this.minimumStock = minimumStock;
        this.stock = stock;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int newStock) {
        stock = newStock;
    }

    public boolean hasActiveRelationships() {
        return false;
    }

    public String getUnit() {
        return unit;
    }

    public int getMinimumStock() {
        return minimumStock;
    }
}
