package ar.uba.fi.ingsoft1.buffet.orders.purchasables;

import ar.uba.fi.ingsoft1.buffet.orders.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderPurchasablesRepository extends JpaRepository<OrderPurchasable, OrderPurchasableId> {
    List<OrderPurchasable> findByOrder(Order order);
}
