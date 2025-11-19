package ar.uba.fi.ingsoft1.buffet.promos.actions.types;

import ar.uba.fi.ingsoft1.buffet.promos.actions.Action;
import ar.uba.fi.ingsoft1.buffet.promos.actions.Applicable;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.Condition;
import ar.uba.fi.ingsoft1.buffet.promos.preview.OrderPreview;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class AndAction extends Action {

    @ManyToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "left_action_id")
    private Action left;

    @ManyToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "right_action_id")
    private Action right;

    @Override
    public void apply(OrderPreview orderPreview) {
        right.apply(orderPreview);
        left.apply(orderPreview);
    }

    public void setRight(Action right) {
        this.right = right;
    }

    public void setLeft(Action left) {
        this.left = left;
    }
}