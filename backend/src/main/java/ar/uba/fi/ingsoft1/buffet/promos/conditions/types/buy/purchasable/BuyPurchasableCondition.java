package ar.uba.fi.ingsoft1.buffet.promos.conditions.types.buy.purchasable;


import ar.uba.fi.ingsoft1.buffet.promos.conditions.Condition;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.types.buy.QuantityEvaluator;
import ar.uba.fi.ingsoft1.buffet.promos.enums.QuantityOperator;
import ar.uba.fi.ingsoft1.buffet.promos.preview.OrderPreview;
import ar.uba.fi.ingsoft1.buffet.promos.preview.OrderPreviewItem;
import jakarta.persistence.Entity;
import lombok.NoArgsConstructor;

@Entity
@NoArgsConstructor
public class BuyPurchasableCondition extends Condition {
    private Long purchasableId;
    private QuantityOperator operator;
    private Integer amount;
    private Float spends;

    public BuyPurchasableCondition(BuyPurchasableConditionDTO dto) {
        purchasableId = dto.getPurchasableId();
        operator = QuantityOperator.valueOf(dto.getOperator());
        if (dto.getAmount() != null) { amount = Math.abs(dto.getAmount()); }
        if (dto.getSpends() != null) { spends = Math.abs(dto.getSpends()); }
    }

    @Override
    public boolean evaluate(OrderPreview orderPreview) {
        int counter = 0;
        float spent = 0F;

        for (OrderPreviewItem item : orderPreview.getItems()) {
            Long itemId = item.getId();

            if (purchasableId.equals(itemId)) {
                counter += item.getAmount();
                spent += item.getTotalPrice();
            }
        }

        QuantityEvaluator evaluator = new QuantityEvaluator(spends, amount, operator);
        return evaluator.evaluateAmount(counter) && evaluator.evaluateSpent(spent);
    }
}
