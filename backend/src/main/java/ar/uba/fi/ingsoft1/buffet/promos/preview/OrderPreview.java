package ar.uba.fi.ingsoft1.buffet.promos.preview;

import ar.uba.fi.ingsoft1.buffet.orders.dtos.OrderCreateDTO;

import java.util.List;

public class OrderPreview {
    private Float total;
    private String paymentType;
    private String mail;
    private String role;
    private List<OrderPreviewItem> items;

    public OrderPreview(OrderCreateDTO order) {
        // TODO agregar el parametro de método de pago
        this.total = order.total();
        // TODO decidir si obtenemos el usuario y el mail lo ve desp

    }

    public OrderCreateDTO toOrderDTO() {
        return null;
    }

    public void setTotal(float newTotal) {
        total = newTotal;
    }

    public float getTotal() {
        return total;
    }
}
