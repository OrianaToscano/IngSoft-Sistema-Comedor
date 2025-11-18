package ar.uba.fi.ingsoft1.buffet.orders;

import ar.uba.fi.ingsoft1.buffet.orders.states.OrderState;
import ar.uba.fi.ingsoft1.buffet.orders.states.OrderStatus;
import ar.uba.fi.ingsoft1.buffet.orders.states.PendingState;
import ar.uba.fi.ingsoft1.buffet.promos.enums.PaymentMethod;
import ar.uba.fi.ingsoft1.buffet.user.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.ColumnDefault;

import java.time.LocalDateTime;

@Entity
@Table(name = "orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_order")
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private String username;

    @ManyToOne
    @JoinColumn(name = "employee_id")
    private User employee;

    @Transient
    private OrderState state;

    @Enumerated(EnumType.STRING)
    @Column(name = "state", nullable = false)
    private OrderStatus status;

    private LocalDateTime acceptedAt;

    private LocalDateTime completedAt;

    private Float finalPrice;

    @Column(name = "payment_method", nullable = false, columnDefinition = "varchar default 'FIUBA_CREDITS'")
    private String paymentMethod;

    public Order(User user, Float finalPrice) {
        this.user = user;
        this.username = user.getUsername();
        this.finalPrice = finalPrice;
        status = OrderStatus.PENDING;
        state = new PendingState();
        paymentMethod = PaymentMethod.FIUBA_CREDITS.toString();
    }

    void advanceToNextStep() {
        state.nextStep(this);
    }

    void cancel() {
        state.cancel(this);
    }

    public void setState(OrderState state) {
        this.state = state;
        status = state.getStatus();
    }

    public void setEmployee(User employee) {
        this.employee = employee;
    }

    public void setAcceptedTimestamp() {
        acceptedAt = LocalDateTime.now();
    }

    public void setCompletedTimestamp() {
        completedAt = LocalDateTime.now();
    }

    @PostLoad
    private void initStateAfterLoad() {
        this.state = status.createState();
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }
}
