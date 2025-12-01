package ar.uba.fi.ingsoft1.buffet.promos.conditions;


import ar.uba.fi.ingsoft1.buffet.promos.conditions.types.buy.category.BuyCategoryConditionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.types.buy.purchasable.BuyPurchasableConditionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.types.day.DayConditionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.types.payment.PaymentMethodConditionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.types.spends.total.SpendsTotalPriceConditionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.types.time.TimeConditionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.types.user.mail.UserMailConditionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.types.user.role.UserRoleConditionDTO;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = BuyCategoryConditionDTO.class, name = "BUY_CATEGORY"),
        @JsonSubTypes.Type(value = BuyPurchasableConditionDTO.class, name = "BUY_PURCHASABLE"),
        @JsonSubTypes.Type(value = SpendsTotalPriceConditionDTO.class, name = "SPENDS_TOTAL_PRICE"),
        @JsonSubTypes.Type(value = UserRoleConditionDTO.class, name = "USER_ROLE"),
        @JsonSubTypes.Type(value = DayConditionDTO.class, name = "DAY"),
        @JsonSubTypes.Type(value = PaymentMethodConditionDTO.class, name = "PAYMENT_METHOD"),
        @JsonSubTypes.Type(value = UserMailConditionDTO.class, name = "USER_MAIL"),
        @JsonSubTypes.Type(value = TimeConditionDTO.class, name = "TIME")
})
public abstract class ConditionDTO { }

