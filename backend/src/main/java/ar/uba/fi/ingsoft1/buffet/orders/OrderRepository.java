package ar.uba.fi.ingsoft1.buffet.orders;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    @Query(value = """
    SELECT o.*
    FROM orders o
    LEFT JOIN users employee ON o.employee_id = employee.id
    WHERE (:status IS NULL OR o.state = :status)
      AND (o.username = :username OR employee.username = :username);
    """,
    nativeQuery = true)
    List<Order> findUserOrdersByStatus(@Param("status") String status, @Param("username") String username);
}
