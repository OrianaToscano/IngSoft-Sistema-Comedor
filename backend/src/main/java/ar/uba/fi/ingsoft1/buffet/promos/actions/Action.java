package ar.uba.fi.ingsoft1.buffet.promos.actions;

import ar.uba.fi.ingsoft1.buffet.promos.preview.OrderPreview;
import jakarta.persistence.*;

@Entity
@Table(name = "actions")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "action_type")
public abstract class Action implements Applicable{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    String type;

    public abstract void apply(OrderPreview orderPreview);
}
