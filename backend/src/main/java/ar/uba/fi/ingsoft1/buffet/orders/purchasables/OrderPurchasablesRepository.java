package ar.uba.fi.ingsoft1.buffet.orders.purchasables;

import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderPurchasablesRepository extends JpaRepository<OrderPurchasable, OrderPurchasableId> {
}
