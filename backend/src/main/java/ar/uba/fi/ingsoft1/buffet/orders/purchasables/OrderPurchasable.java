package ar.uba.fi.ingsoft1.buffet.orders.purchasables;

import ar.uba.fi.ingsoft1.buffet.orders.Order;
import ar.uba.fi.ingsoft1.buffet.purchasables.Purchasable;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "order_purchasables")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderPurchasable {

    @EmbeddedId
    private OrderPurchasableId id;

    @ManyToOne
    @MapsId("orderId")
    @JoinColumn(name = "id_order")
    private Order order;

    @ManyToOne
    @MapsId("purchasableId")
    @JoinColumn(name = "id_purchasable")
    private Purchasable purchasable;

    @NotNull
    private Integer amount;
}
