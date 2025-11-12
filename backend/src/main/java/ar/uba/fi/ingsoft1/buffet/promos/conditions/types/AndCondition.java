package ar.uba.fi.ingsoft1.buffet.promos.conditions.types;

import ar.uba.fi.ingsoft1.buffet.promos.conditions.Condition;
import ar.uba.fi.ingsoft1.buffet.promos.preview.OrderPreview;
import jakarta.persistence.*;

@Entity
public class AndCondition extends Condition {

    @ManyToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "left_condition_id")
    private Condition left;

    @ManyToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "right_condition_id")
    private Condition right;

    @Override
    public boolean evaluate(OrderPreview orderPreview) {
        return left.evaluate(orderPreview) && right.evaluate(orderPreview);
    }

    public void setLeft(Condition condition) {
        this.left = condition;
    }

    public void setRight(Condition condition) {
        this.right = condition;
    }
}