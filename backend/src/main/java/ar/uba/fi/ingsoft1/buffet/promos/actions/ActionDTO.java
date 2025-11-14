package ar.uba.fi.ingsoft1.buffet.promos.actions;

import ar.uba.fi.ingsoft1.buffet.promos.actions.types.add.purchasable.AddPurchasableActionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.actions.types.discount.category.CategoryDiscountActionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.actions.types.discount.purchasable.PurchasableDiscountActionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.actions.types.discount.total.TotalDiscountActionDTO;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = AddPurchasableActionDTO.class, name = "ADD_PURCHASABLE"),
        @JsonSubTypes.Type(value = TotalDiscountActionDTO.class, name = "TOTAL_DISCOUNT"),
        @JsonSubTypes.Type(value = PurchasableDiscountActionDTO.class, name = "PURCHASABLE_DISCOUNT"),
        @JsonSubTypes.Type(value = CategoryDiscountActionDTO.class, name = "CATEGORY_DISCOUNT")
})
public abstract class ActionDTO { }

