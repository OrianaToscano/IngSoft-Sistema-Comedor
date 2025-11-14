package ar.uba.fi.ingsoft1.buffet.promos.conditions.types.buy.category;

import ar.uba.fi.ingsoft1.buffet.promos.conditions.Condition;
import ar.uba.fi.ingsoft1.buffet.promos.enums.QuantityOperator;
import ar.uba.fi.ingsoft1.buffet.promos.preview.OrderPreview;
import jakarta.persistence.Entity;
import lombok.NoArgsConstructor;

@Entity
@NoArgsConstructor
public class BuyCategoryCondition extends Condition {
    private String category;
    private QuantityOperator operator;
    private Integer amount;
    private Integer spends;

    @Override
    public boolean evaluate(OrderPreview orderPreview) {
        return true;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public BuyCategoryCondition(BuyCategoryConditionDTO dto) {
        category = dto.getCategory();
        operator = QuantityOperator.valueOf(dto.getOperator());
        amount = dto.getAmount();
        spends = dto.getSpends();
    }
}
