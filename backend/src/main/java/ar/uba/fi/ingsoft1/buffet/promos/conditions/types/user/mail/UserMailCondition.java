package ar.uba.fi.ingsoft1.buffet.promos.conditions.types.user.mail;

import ar.uba.fi.ingsoft1.buffet.promos.conditions.Condition;
import ar.uba.fi.ingsoft1.buffet.promos.preview.OrderPreview;
import jakarta.persistence.Entity;
import lombok.NoArgsConstructor;

@Entity
@NoArgsConstructor
public class UserMailCondition extends Condition {
    private String domain;

    public UserMailCondition(UserMailConditionDTO dto) {
        domain = dto.getDomain();
    }

    @Override
    public boolean evaluate(OrderPreview orderPreview) {
        return orderPreview.getMail().endsWith(domain);
    }
}
