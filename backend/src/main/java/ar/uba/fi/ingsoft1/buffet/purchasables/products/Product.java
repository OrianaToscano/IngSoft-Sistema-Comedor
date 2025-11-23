package ar.uba.fi.ingsoft1.buffet.purchasables.products;

import ar.uba.fi.ingsoft1.buffet.purchasables.Purchasable;
import ar.uba.fi.ingsoft1.buffet.purchasables.PurchasableVisitor;
import jakarta.persistence.*;
import lombok.NoArgsConstructor;

import java.util.Map;

@Entity
@DiscriminatorValue("product")
@NoArgsConstructor
public class Product extends Purchasable {

    private static final String RELATIONSHIP_TABLE = "Product_Ingredients";
    private static final String OWN_ID = "id_product";
    private static final String COMPONENT_ID = "id_ingredient";
    private static final String COMPONENT_AMOUNT = "ingredient_amount";

    @ElementCollection
    @CollectionTable(
            name = RELATIONSHIP_TABLE,
            joinColumns = @JoinColumn(name = OWN_ID))
    @MapKeyColumn(name = COMPONENT_ID)
    @Column(name = COMPONENT_AMOUNT)
    private Map<Long, Integer> ingredients;

    public Product(String name, String description, String category, Float price, String photoUrl, Map<Long, Integer> ingredients) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.price = price;
        this.photoUrl = photoUrl;
        this.ingredients = ingredients;
        this.active = true;
    }

    public Map<Long, Integer> getComponents() {
        return ingredients;
    }

    public <T> T accept(PurchasableVisitor<T> visitor) {
        return visitor.visit(this);
    }
}
