package ar.uba.fi.ingsoft1.buffet.promos.actions.types.discount.category;

import ar.uba.fi.ingsoft1.buffet.promos.actions.Action;
import ar.uba.fi.ingsoft1.buffet.promos.actions.types.discount.DiscountApplier;
import ar.uba.fi.ingsoft1.buffet.promos.enums.DiscountType;
import ar.uba.fi.ingsoft1.buffet.promos.preview.OrderPreview;
import ar.uba.fi.ingsoft1.buffet.promos.preview.OrderPreviewItem;
import ar.uba.fi.ingsoft1.buffet.promos.preview.OrderPreviewItemComparator;
import ar.uba.fi.ingsoft1.buffet.purchasables.dtos.PurchasableDTO;
import jakarta.persistence.Entity;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Entity
@NoArgsConstructor
public class CategoryDiscountAction extends Action {
    private String category;
    private Integer amount;
    private DiscountType discountType;
    private Integer discountValue;

    public CategoryDiscountAction(CategoryDiscountActionDTO dto) {
        category = dto.getCategory();
        if (dto.getAmount() != null) { amount = Math.abs(dto.getAmount()); }

        discountType = DiscountType.valueOf(dto.getDiscountType());
        if (discountType.equals(DiscountType.FIXED)) { discountValue = Math.abs(dto.getDiscountValue()); }
        else { discountValue = Math.abs(dto.getDiscountValue()) % 101; }
    }

    @Override
    public void apply(OrderPreview orderPreview) {
        switch (discountType) {
            case DiscountType.FIXED:
                applyFixed(orderPreview);
                break;
            case DiscountType.PERCENTAGE:
                applyPercentage(orderPreview);
                break;
        }
    }

    private void applyPercentage(OrderPreview orderPreview) {
        List<OrderPreviewItem> itemsWithCategoryRequired = findItems(orderPreview);

        int lastingAmount = amount;
        DiscountApplier applier = new DiscountApplier(orderPreview);
        for (OrderPreviewItem item : itemsWithCategoryRequired) {
            int currentAmount = item.getAmount();

            if (currentAmount > lastingAmount) {
                currentAmount = lastingAmount;
            }

            float unitPrice = orderPreview.getPurchasablePriceById(item.getId());

            float totalToDiscount = (discountValue / 100F) * unitPrice * currentAmount;

            applier.applyDiscount(item, totalToDiscount);

            lastingAmount -= currentAmount;
            if (lastingAmount <= 0) break;
        }

    }

    private void applyFixed(OrderPreview orderPreview) {
        List<OrderPreviewItem> itemsWithCategoryRequired = findItems(orderPreview);

        DiscountApplier applier = new DiscountApplier(orderPreview);

        float leftToDiscount = discountValue;
        for (OrderPreviewItem item : itemsWithCategoryRequired) {
            float currentItemPrice = item.getTotalPrice();

            float totalToDiscount = Math.min(leftToDiscount, currentItemPrice);

            applier.applyDiscount(item, totalToDiscount);

            leftToDiscount -= totalToDiscount;
            if (leftToDiscount <= 0) break;
        }

    }

    private List<OrderPreviewItem> findItems(OrderPreview orderPreview) {
        List<OrderPreviewItem> filteredItems = orderPreview.getItems().stream()
                .filter(orderPreviewItem -> {
                    PurchasableDTO purchasable = orderPreview.getPurchasableById(orderPreviewItem.getId());
                    return category.equals(purchasable.category());
                })
                .toList();

        List<OrderPreviewItem> itemsWithCategoryRequired = new ArrayList<>(filteredItems);

        itemsWithCategoryRequired.sort(
                Comparator.comparing((OrderPreviewItem item) ->
                        orderPreview.getPurchasablePriceById(item.getId())
                ).reversed()
        );

        return itemsWithCategoryRequired;
    }
}
