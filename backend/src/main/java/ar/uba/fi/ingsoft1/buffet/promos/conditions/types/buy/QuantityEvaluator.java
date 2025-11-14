package ar.uba.fi.ingsoft1.buffet.promos.conditions.types.buy;

import ar.uba.fi.ingsoft1.buffet.promos.enums.QuantityOperator;

public class QuantityEvaluator {

    private final Float spends;
    private final Integer amount;
    private final QuantityOperator operator;

    public QuantityEvaluator(Float spends, Integer amount, QuantityOperator operator) {
        this.spends = spends;
        this.amount = amount;
        this.operator = operator;
    }

    public boolean evaluateSpent(float totalSpent) {
        if (spends == null) return true;

        switch (operator) {
            case EXACTLY -> {
                return spends.equals(totalSpent);
            }
            case AT_LEAST -> {
                return spends < totalSpent;
            }
            case AT_MOST -> {
                return spends > totalSpent;
            }
        }
        return false;
    }


    public boolean evaluateAmount(int amountBought) {
        if (amount == null) return true;

        switch (operator) {
            case EXACTLY -> {
                return amount.equals(amountBought);
            }
            case AT_LEAST -> {
                return amount < amountBought;
            }
            case AT_MOST -> {
                return amount > amountBought;
            }
        }
        return false;
    }
}
