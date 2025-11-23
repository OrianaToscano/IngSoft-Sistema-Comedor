package ar.uba.fi.ingsoft1.buffet.purchasables.combos;

import ar.uba.fi.ingsoft1.buffet.purchasables.Purchasable;
import ar.uba.fi.ingsoft1.buffet.purchasables.PurchasableVisitor;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.util.Map;

@Entity
@DiscriminatorValue("combo")
@NoArgsConstructor
@AllArgsConstructor
public class Combo extends Purchasable {

    private static final String RELATIONSHIP_TABLE = "Combo_Products";
    private static final String OWN_ID = "id_combo";
    private static final String COMPONENT_ID = "id_product";
    private static final String COMPONENT_AMOUNT = "product_amount";

    @ElementCollection
    @CollectionTable(
            name = RELATIONSHIP_TABLE,
            joinColumns = @JoinColumn(name = OWN_ID))
    @MapKeyColumn(name = COMPONENT_ID)
    @Column(name = COMPONENT_AMOUNT)
    private Map<Long, Integer> products;

    public Combo(String name, String description, String category, Float price, String photoUrl, Map<Long, Integer> products) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.price = price;
        this.photoUrl = photoUrl;
        this.products = products;
        this.active = true;
    }

    public Map<Long, Integer> getComponents() {
        return products; // devuelve el map real de productos y cantidades
    }

    public <T> T accept(PurchasableVisitor<T> visitor) {
        return visitor.visit(this);
    }
}
