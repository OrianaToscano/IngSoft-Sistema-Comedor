package ar.uba.fi.ingsoft1.buffet.promos.conditions.types.day;

import ar.uba.fi.ingsoft1.buffet.promos.conditions.Condition;
import ar.uba.fi.ingsoft1.buffet.promos.preview.OrderPreview;
import jakarta.persistence.Entity;
import lombok.NoArgsConstructor;

import java.time.DayOfWeek;
import java.time.LocalDateTime;

@Entity
@NoArgsConstructor
public class DayCondition extends Condition {
    private DayOfWeek dayOfWeek;

    public DayCondition(DayConditionDTO dto) {
        dayOfWeek = DayOfWeek.valueOf(dto.getDay());
    }

    @Override
    public boolean evaluate(OrderPreview orderPreview) {
        return dayOfWeek.equals(LocalDateTime.now().getDayOfWeek());
    }
}
