package ar.uba.fi.ingsoft1.buffet.purchasables;

import jakarta.persistence.*;

import java.util.Map;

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
    protected Boolean active;
    protected String photoUrl;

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

    public String getPhotoUrl() { return photoUrl; }

    public void setPrice(float newPrice) {
        price = newPrice;
    }

    public boolean isActive() {
        return active;
    }

    public void logicallyDelete() {
        this.active = false;
    }

    public abstract Map<Long, Integer> getComponents();

    public abstract <T> T accept(PurchasableVisitor<T> visitor);
}
