package ar.uba.fi.ingsoft1.buffet.promos;

import ar.uba.fi.ingsoft1.buffet.promos.actions.Action;
import ar.uba.fi.ingsoft1.buffet.promos.actions.Applicable;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.Condition;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.Evaluable;
import ar.uba.fi.ingsoft1.buffet.promos.preview.OrderPreview;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "promos")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Promo implements Evaluable, Applicable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_promo")
    private Long id;

    private String name;
    private String description;
    private boolean active;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "condition_id")
    private Condition condition;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "action_id")
    private Action action;

    public Promo(String name, String description) {
        this.name = name;
        this.description = description;


        this.active = true;
    }

    @Override
    public void apply(OrderPreview orderPreview) {
        action.apply(orderPreview);
    }

    @Override
    public boolean evaluate(OrderPreview orderPreview) {
        return condition.evaluate(orderPreview);
    }

    public boolean isActive() {
        return active;
    }

    public void logicallyDelete() {
        this.active = false;
    }

    public void setCondition(Condition condition) {
        this.condition = condition;
    }

    public void setAction(Action action) {
        this.action = action;
    }

}
