package ar.uba.fi.ingsoft1.buffet.purchasables;

import jakarta.persistence.*;

@Entity
@Table(name = "Purchasables")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "type", discriminatorType = DiscriminatorType.STRING)
public abstract class Purchasable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_purchasable")
    private Long id;

    protected String name;
    protected String description;
    protected String category;
    protected Float price;

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getCategory() {
        return category;
    }

    public Float getPrice() {
        return price;
    }

    public void setPrice(float newPrice) {
        price = newPrice;
    }

    public abstract boolean isAvailable();

    public abstract boolean hasActiveRelationships();
}
