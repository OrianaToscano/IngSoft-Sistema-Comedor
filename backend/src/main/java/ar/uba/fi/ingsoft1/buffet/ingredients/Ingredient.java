package ar.uba.fi.ingsoft1.buffet.ingredients;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "Ingredients")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Ingredient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_ingredient")
    private Long id;

    private String name;

    private int stock;

    private String unit;

    private int minimumStock;

    private Boolean active;

    public Ingredient(String name, int stock, String unit, int minimumStock) {
        this.name = name;
        this.unit = unit;
        this.minimumStock = minimumStock;
        this.stock = stock;
        this.active = true;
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

    public boolean isActive() {
        return active;
    }

    public void logicallyDelete() {
        this.active = false;
    }
}
