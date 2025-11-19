package ar.uba.fi.ingsoft1.buffet.promos.factories.interfaces;

import ar.uba.fi.ingsoft1.buffet.promos.actions.Action;
import ar.uba.fi.ingsoft1.buffet.promos.actions.ActionDTO;

import java.util.List;

public interface ActionFactory {
    Action buildActions(List<ActionDTO> actions);
}
