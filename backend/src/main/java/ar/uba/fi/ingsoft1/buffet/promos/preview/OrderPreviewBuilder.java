package ar.uba.fi.ingsoft1.buffet.promos.preview;

import ar.uba.fi.ingsoft1.buffet.config.security.SecurityConfig;
import ar.uba.fi.ingsoft1.buffet.orders.dtos.OrderCreateDTO;
import ar.uba.fi.ingsoft1.buffet.promos.enums.PaymentMethod;
import ar.uba.fi.ingsoft1.buffet.purchasables.dtos.PurchasableDTO;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class OrderPreviewBuilder {
    private OrderCreateDTO order;
    private Map<Long, PurchasableDTO> purchasablesById;
    private PaymentMethod paymentMethod;
    private String username;
    private String mail;
    private String role;
    private List<OrderPreviewItem> items;

    public OrderPreview build() {
        OrderPreview orderPreview = new OrderPreview(order, purchasablesById, items);
        orderPreview.setUsername(username);
        orderPreview.setMail(mail);
        orderPreview.setRole(role);
        orderPreview.setPaymentMethod(paymentMethod);
        return orderPreview;
    }

    public OrderPreviewBuilder() {
        this.items = new ArrayList<OrderPreviewItem>();
    }

    public OrderPreviewBuilder setOrder(OrderCreateDTO order) {
        this.order = order;
        return this;
    }

    public OrderPreviewBuilder setPaymentMethod(String paymentMethod) {
        if (!Arrays.stream(PaymentMethod.values()).anyMatch(value -> value.toString().equals(paymentMethod))) {
            throw new IllegalArgumentException("Invalid Payment Method");
        }
        this.paymentMethod = PaymentMethod.valueOf(paymentMethod);
        return this;
    }

    public OrderPreviewBuilder setMail(String mail) {
        this.mail = mail;
        return this;
    }

    public OrderPreviewBuilder setRole(String role) {
        this.role = role;
        return this;
    }

    public OrderPreviewBuilder addItem(OrderPreviewItem newItem) {
        newItem.setOriginalAmount(newItem.toPurchasableItem().amount());
        this.items.add(newItem);
        return this;
    }

    public OrderPreviewBuilder setPurchasables(Map<Long, PurchasableDTO> purchasablesById) {
        this.purchasablesById = purchasablesById;
        return this;
    }

    public OrderPreviewBuilder setUsername(String username) {
        this.username = username;
        return this;
    }
}
