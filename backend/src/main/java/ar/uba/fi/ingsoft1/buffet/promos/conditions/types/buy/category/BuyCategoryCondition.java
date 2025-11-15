package ar.uba.fi.ingsoft1.buffet.promos.conditions.types.buy.category;

import ar.uba.fi.ingsoft1.buffet.promos.conditions.Condition;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.types.QuantityEvaluator;
import ar.uba.fi.ingsoft1.buffet.promos.enums.QuantityOperator;
import ar.uba.fi.ingsoft1.buffet.promos.preview.OrderPreview;
import ar.uba.fi.ingsoft1.buffet.promos.preview.OrderPreviewItem;
import jakarta.persistence.Entity;
import lombok.NoArgsConstructor;

@Entity
@NoArgsConstructor
public class BuyCategoryCondition extends Condition {
    private String category;
    private QuantityOperator operator;
    private Integer amount;
    private Float spends;

    @Override
    public boolean evaluate(OrderPreview orderPreview) {
        int counter = 0;
        float spent = 0F;

        for (OrderPreviewItem item : orderPreview.getItems()) {
            Long itemId = item.getId();
            String itemCategory = orderPreview.getPurchasableById(itemId).category();

            if (category.equals(itemCategory)) {
                counter += item.getAmount();
                spent += item.getTotalPrice();
            }
        }

        QuantityEvaluator evaluator = new QuantityEvaluator(spends, amount, operator);
        return evaluator.evaluateAmount(counter) && evaluator.evaluateSpent(spent);
    }

    // TODO ver si hay q borrar esto
    public void setCategory(String category) {
        this.category = category;
    }

    public BuyCategoryCondition(BuyCategoryConditionDTO dto) {
        category = dto.getCategory();
        operator = QuantityOperator.valueOf(dto.getOperator());
        if (dto.getAmount() != null) { amount = Math.abs(dto.getAmount()); }
        if (dto.getSpends() != null) { spends = Math.abs(dto.getSpends()); }
    }
}
