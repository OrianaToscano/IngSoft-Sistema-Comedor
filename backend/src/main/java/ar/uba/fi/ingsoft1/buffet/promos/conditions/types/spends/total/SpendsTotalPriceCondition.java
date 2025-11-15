package ar.uba.fi.ingsoft1.buffet.promos.conditions.types.spends.total;

import ar.uba.fi.ingsoft1.buffet.promos.conditions.Condition;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.types.QuantityEvaluator;
import ar.uba.fi.ingsoft1.buffet.promos.enums.QuantityOperator;
import ar.uba.fi.ingsoft1.buffet.promos.preview.OrderPreview;
import jakarta.persistence.Entity;
import lombok.NoArgsConstructor;

@Entity
@NoArgsConstructor
public class SpendsTotalPriceCondition extends Condition {

    private QuantityOperator operator;
    private Float spends;

    public SpendsTotalPriceCondition(SpendsTotalPriceConditionDTO dto) {
        operator = QuantityOperator.valueOf(dto.getOperator());
        spends = dto.getSpends();
    }

    @Override
    public boolean evaluate(OrderPreview orderPreview) {
        QuantityEvaluator evaluator = new QuantityEvaluator(spends, null, operator);

        return evaluator.evaluateSpent(orderPreview.getTotal());
    }
}
