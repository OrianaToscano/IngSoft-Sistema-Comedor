package ar.uba.fi.ingsoft1.buffet.promos.preview;

import ar.uba.fi.ingsoft1.buffet.orders.dtos.OrderCreateDTO;
import ar.uba.fi.ingsoft1.buffet.promos.dtos.OrderComparisonDTO;
import ar.uba.fi.ingsoft1.buffet.promos.dtos.OrderItemComparisonDTO;
import ar.uba.fi.ingsoft1.buffet.promos.enums.PaymentMethod;
import ar.uba.fi.ingsoft1.buffet.purchasables.dtos.PurchasableDTO;
import ar.uba.fi.ingsoft1.buffet.stock.PurchasableItem;
import jakarta.persistence.criteria.CriteriaBuilder;
import org.springdoc.api.OpenApiResourceNotFoundException;

import java.util.*;

public class OrderPreview {
    private Map<Long, PurchasableDTO> purchasablesById;
    private Float total;
    private final Float originalTotal;
    private PaymentMethod paymentMethod;
    private String username;
    private String mail;
    private String role;
    private List<OrderPreviewItem> items;

    public OrderPreview(OrderCreateDTO order, Map<Long, PurchasableDTO> purchasablesById, List<OrderPreviewItem> items) {
        this.total = order.total();
        this.originalTotal = order.total();
        this.purchasablesById = purchasablesById;
        this.items = items;
    }

    public OrderCreateDTO toOrderDTO() {
        List<PurchasableItem> purchasableItems = items
                .stream()
                .map(OrderPreviewItem::toPurchasableItem)
                .toList();

        return new OrderCreateDTO(purchasableItems, total, paymentMethod.toString());
    }

    public List<OrderPreviewItem> getItems() {
        return items;
    }

    public PurchasableDTO getPurchasableById(Long purchasableId) {
        return purchasablesById.getOrDefault(purchasableId, null);
    }

    public Float getPurchasablePriceById(Long purchasableId) {
        if (!purchasablesById.containsKey(purchasableId)) {
            throw new OpenApiResourceNotFoundException("Purchasable Not found");
        }

        return purchasablesById.get(purchasableId).price();
    }

    public void addPurchasableById(Long purchasableId, Float price, Integer amount) {
        OrderPreviewItem newItem = null;
        for (OrderPreviewItem item : items) {
            if (purchasableId.equals(item.getId())) {
                newItem = item;
                break;
            }
        }

        if (newItem != null) {
            Integer previousAmount = newItem.getAmount();
            int newAmount = previousAmount + amount;
            int quantityOfAvailablePurchasables = getPurchasableById(newItem.getId()).available();

            if (newAmount > quantityOfAvailablePurchasables) {
                return; // Not enough stock
            }

            this.items.remove(newItem);
            this.total -= newItem.getTotalPrice();

            newItem.setAmount(previousAmount + amount);

            Float previousPrice = newItem.getTotalPrice();
            Float addedPrice = price * amount;
            newItem.setPrice(previousPrice + addedPrice);
        } else {
            PurchasableDTO purchasableDTO = purchasablesById.get(purchasableId);

            if (amount > purchasableDTO.available()) {
                return; // Not enough stock
            }

            PurchasableItem purchasableItem = new PurchasableItem(purchasableId, purchasableDTO.name(), amount);
            newItem = new OrderPreviewItem(purchasableItem, price * amount);

        }
        this.total += newItem.getTotalPrice();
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

    public Float getOriginalTotal() {
        return originalTotal;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getUsername() {
        return username;
    }
}
