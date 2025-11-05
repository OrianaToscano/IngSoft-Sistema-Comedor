package ar.uba.fi.ingsoft1.buffet.orders.purchasables;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
@NoArgsConstructor
@AllArgsConstructor
public class OrderPurchasableId implements Serializable {

    private Long orderId;
    private Long purchasableId;

    @Override
    public boolean equals(Object key) {
        if (this == key) return true;
        if (!(key instanceof OrderPurchasableId otherKey)) return false;
        return Objects.equals(orderId, otherKey.orderId) &&
                Objects.equals(purchasableId, otherKey.purchasableId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(orderId, purchasableId);
    }
}
