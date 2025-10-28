package ar.uba.fi.ingsoft1.buffet.orders;

import java.time.LocalDateTime;
import java.util.List;

import ar.uba.fi.ingsoft1.buffet.user.User;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Order {
    @Id
    @GeneratedValue
    private Long id;

    @OneToMany(cascade = CascadeType.ALL, mappedBy = "order", fetch = FetchType.LAZY)
    private List<OrderedPurchasable> purchasables;

    private OrderState state;

    private LocalDateTime date;

    @ManyToOne()
    @JoinColumn(name = "user_id")
    private User user;

    public Order(List<OrderedPurchasable> purchasables, OrderState state, LocalDateTime date) {
        this.purchasables = purchasables;
        this.state = state;
        this.date = date;
    }
}
