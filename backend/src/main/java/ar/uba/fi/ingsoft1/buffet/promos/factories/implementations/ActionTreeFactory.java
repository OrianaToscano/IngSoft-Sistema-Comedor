package ar.uba.fi.ingsoft1.buffet.promos.factories.implementations;

import ar.uba.fi.ingsoft1.buffet.promos.actions.Action;
import ar.uba.fi.ingsoft1.buffet.promos.actions.ActionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.actions.ActionMapper;
import ar.uba.fi.ingsoft1.buffet.promos.actions.types.AndAction;
import ar.uba.fi.ingsoft1.buffet.promos.factories.interfaces.ActionFactory;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ActionTreeFactory implements ActionFactory {

    private final ActionMapper actionMapper;

    public ActionTreeFactory(ActionMapper actionMapper) {
        this.actionMapper = actionMapper;
    }

    @Override
    public Action buildActions(List<ActionDTO> actions) {
        if (actions == null || actions.isEmpty()) return null;
        if (actions.size() == 1) {
            return actionMapper.toEntity(actions.get(0));
        }

        Action accumulator = actionMapper.toEntity(actions.get(0));

        // generates AND(AND(action[0], action[1]), action[2]) and so on
        for (int i = 1; i < actions.size(); i++) {
            Action next = actionMapper.toEntity(actions.get(i));
            AndAction and = new AndAction();
            and.setLeft(accumulator);
            and.setRight(next);
            accumulator = and;
        }
        return accumulator;
    }
}
