package ar.uba.fi.ingsoft1.buffet.orders;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class OrderedPurchasable {
     @Id
    @GeneratedValue
    private Long id;

    private Long originalPurchasableId;

    private String name;

    private String description;

    private String category;

    private float price;

    private Boolean available;


    @ManyToOne
    @JoinColumn(name = "order_id")
    @JsonIgnore
    private Order order;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "ordered_purchasable_id")
    private List<Attribute> attributes = new ArrayList<>();

    public OrderedPurchasable(Long originalPurchasableId, String name, String description, String category, float price, Boolean available,  List<Attribute> attributes) {
        this.originalPurchasableId = originalPurchasableId;
        this.name = name;
        this.description = description;
        this.category = category;
        this.price = price;
        this.available = available;
        this.attributes = new ArrayList<>(attributes);
    }
}
