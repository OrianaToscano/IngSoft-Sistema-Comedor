package ar.uba.fi.ingsoft1.buffet.promos.conditions;

import ar.uba.fi.ingsoft1.buffet.promos.preview.OrderPreview;

public interface Evaluable {
    boolean evaluate(OrderPreview orderPreview);
}
