package ar.uba.fi.ingsoft1.buffet.promos.preview;

import ar.uba.fi.ingsoft1.buffet.orders.dtos.OrderCreateDTO;
import ar.uba.fi.ingsoft1.buffet.promos.enums.PaymentMethod;
import ar.uba.fi.ingsoft1.buffet.stock.PurchasableItem;

import java.util.*;

public class OrderPreview {
    private Float total;
    private PaymentMethod paymentMethod;
    private String username;
    private String mail;
    private String role;
    private List<OrderPreviewItem> items;

    public OrderPreview(OrderCreateDTO order) {
        this.total = order.total();
        this.username = order.username();
    }

    public OrderCreateDTO toOrderDTO() {
        List<PurchasableItem> purchasableItems = itemsToPurchasables();

        return new OrderCreateDTO(purchasableItems, total, username);
    }

    private List<PurchasableItem> itemsToPurchasables() {
        Set<Long> idsSaved = Set.of();

        List<PurchasableItem> purchasableItems = List.of();

        for (OrderPreviewItem item : items) {
            Long purchasableId = item.getId();
            if (!idsSaved.contains(purchasableId)) {
                idsSaved.add(purchasableId);

                Integer amount = getAmountOfPurchasable(purchasableId);
                String name = item.getName();
                PurchasableItem newItem = new PurchasableItem(purchasableId, name, amount);

                purchasableItems.add(newItem);
            }
        }

        return purchasableItems;
    }

    public Integer getAmountOfPurchasable(Long purchasableId) {
        Integer counter = 0;
        for (OrderPreviewItem item : items) {
            if (purchasableId.equals(item.getId())) {
                counter++;
            }
        }
        return counter;
    }

    public void addItem(OrderPreviewItem newItem) {
        this.total += newItem.getPrice();
        this.items.add(newItem);
    }

    public void setTotal(float newTotal) {
        total = newTotal;
    }

    public float getTotal() {
        return total;
    }

    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public String getMail() {
        return mail;
    }

    public void setMail(String mail) {
        this.mail = mail;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
