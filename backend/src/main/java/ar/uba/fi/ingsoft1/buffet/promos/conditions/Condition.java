package ar.uba.fi.ingsoft1.buffet.promos.conditions;

import ar.uba.fi.ingsoft1.buffet.promos.preview.OrderPreview;
import jakarta.persistence.*;

@Entity
@Table(name = "conditions")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "cond_type")
public abstract class Condition implements Evaluable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String type;

    public abstract boolean evaluate(OrderPreview orderPreview);
}
