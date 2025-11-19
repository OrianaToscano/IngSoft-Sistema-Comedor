package ar.uba.fi.ingsoft1.buffet.promos.conditions.types.payment;

import ar.uba.fi.ingsoft1.buffet.promos.conditions.Condition;
import ar.uba.fi.ingsoft1.buffet.promos.enums.PaymentMethod;
import ar.uba.fi.ingsoft1.buffet.promos.preview.OrderPreview;
import jakarta.persistence.Entity;
import lombok.NoArgsConstructor;

@Entity
@NoArgsConstructor
public class PaymentMethodCondition extends Condition {
    private PaymentMethod paymentMethod;

    public PaymentMethodCondition(PaymentMethodConditionDTO dto) {
        paymentMethod = PaymentMethod.valueOf(dto.getPayment());
    }

    @Override
    public boolean evaluate(OrderPreview orderPreview) {
        return paymentMethod.equals(orderPreview.getPaymentMethod());
    }
}
