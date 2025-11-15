package ar.uba.fi.ingsoft1.buffet.promos.conditions.types.user.role;

import ar.uba.fi.ingsoft1.buffet.promos.conditions.Condition;
import ar.uba.fi.ingsoft1.buffet.promos.preview.OrderPreview;
import jakarta.persistence.Entity;
import lombok.NoArgsConstructor;

@Entity
@NoArgsConstructor
public class UserRoleCondition extends Condition {
    private String expectedRole;

    public UserRoleCondition(UserRoleConditionDTO dto) {
        expectedRole = dto.getRole();
    }

    @Override
    public boolean evaluate(OrderPreview orderPreview) {
        return expectedRole.equals(orderPreview.getRole());
    }
}
