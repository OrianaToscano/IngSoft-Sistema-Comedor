package ar.uba.fi.ingsoft1.buffet.promos.actions;

import ar.uba.fi.ingsoft1.buffet.promos.preview.OrderPreview;

public interface Applicable {
    void apply(OrderPreview orderPreview);
}
