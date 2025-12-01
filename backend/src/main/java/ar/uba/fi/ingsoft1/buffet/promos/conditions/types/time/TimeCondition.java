package ar.uba.fi.ingsoft1.buffet.promos.conditions.types.time;

import ar.uba.fi.ingsoft1.buffet.orders.Order;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.Condition;
import ar.uba.fi.ingsoft1.buffet.promos.enums.OrderOperator;
import ar.uba.fi.ingsoft1.buffet.promos.preview.OrderPreview;
import jakarta.persistence.Entity;
import lombok.NoArgsConstructor;
import java.time.LocalTime;
import java.util.Objects;

@Entity
@NoArgsConstructor
public class TimeCondition extends Condition {
    private LocalTime time;
    private OrderOperator operator;

    public TimeCondition(TimeConditionDTO dto) {
        operator = OrderOperator.valueOf(dto.getOperator());

        int minute = 0;
        int hour = 0;

        if (dto.getHour() != null) { hour = Math.abs(dto.getHour()) % 24; }
        if (dto.getMinute() != null) { minute = Math.abs(dto.getHour()) % 60; }

        time = LocalTime.of(hour, minute);
    }

    @Override
    public boolean evaluate(OrderPreview orderPreview) {
        LocalTime now = LocalTime.now();

        if (OrderOperator.BEFORE.equals(operator)) {
            return now.isBefore(time);
        }
        return now.isAfter(time) || now.equals(time);
    }
}
