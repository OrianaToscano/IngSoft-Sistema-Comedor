import {Operator, DiscountType, WeekDay, TimeOperator} from "@/config/constants/promo-elements.ts"
import {
    BasePromoPayload, BuyPurchasablePayload, BuyCategoryPayload, SpendsTotalPricePayload,
    UserRolePayload, DayPayload, PaymentMethodPayload, UserMailPayload, AddPurchasablePayload,
    TotalDiscountPayload, PurchasableDiscountPayload, CategoryDiscountPayload, TimePayload,
} from "@/models/PromoBuild/PromoPayloads"

import { PromoConditionType, PromoActionType, PromoButtonType } from "@/config/constants/promo-elements.ts";
import {UserRole} from "@/config/constants/roles.ts";
import {PaymentMethod} from "@/config/constants/payment-methods.ts";

export type TempValues = Record<string, string | number | null | undefined>;
export type FactoryFn = (v: TempValues) => BasePromoPayload;

export const PromoFactoryMap: Record<PromoButtonType, FactoryFn> = {
    [PromoConditionType.BUY_PURCHASABLE]: (v: TempValues) =>
        new BuyPurchasablePayload(
            Number(v.producto),
            v.condicion as Operator,
            Number(v.cantidad),
            v.gastoMinimo ? Number(v.gastoMinimo) : null
        ),

    [PromoConditionType.BUY_CATEGORY]: (v: TempValues) =>
        new BuyCategoryPayload(
            v.categoria as string,
            v.condicion as Operator,
            Number(v.cantidad),
            v.gastoMinimo ? Number(v.gastoMinimo) : null
        ),

    [PromoConditionType.SPENDS_TOTAL_PRICE]: (v: TempValues) =>
        new SpendsTotalPricePayload(
            v.condicion as Operator,
            Number(v.monto)
        ),

    [PromoConditionType.USER_ROLE]: (v: TempValues) =>
        new UserRolePayload(v.rol as UserRole),

    [PromoConditionType.DAY]: (v: TempValues) =>
        new DayPayload(v.dia as WeekDay),

    [PromoConditionType.PAYMENT_METHOD]: (v: TempValues) =>
        new PaymentMethodPayload(v.pago as PaymentMethod),

    [PromoConditionType.USER_MAIL]: (v: TempValues) =>
        new UserMailPayload(v.dominio as string),

    [PromoConditionType.TIME]: (v: TempValues) =>
        new TimePayload(
            Number(v.hour),
            Number(v.minute),
            v.operator as TimeOperator
        ),

    [PromoActionType.ADD_PURCHASABLE]: (v: TempValues) =>
        new AddPurchasablePayload(
            Number(v.producto),
            Number(v.cantidad),
            v.tipoDescuento as DiscountType,
            Number(v.valorDescuento)
        ),

    [PromoActionType.TOTAL_DISCOUNT]: (v: TempValues) =>
        new TotalDiscountPayload(
            v.tipoDescuento as DiscountType,
            Number(v.valorDescuento)
        ),

    [PromoActionType.PURCHASABLE_DISCOUNT]: (v: TempValues) =>
        new PurchasableDiscountPayload(
            Number(v.producto),
            Number(v.cantidad),
            v.tipoDescuento as DiscountType,
            Number(v.valorDescuento)
        ),

    [PromoActionType.CATEGORY_DISCOUNT]: (v: TempValues) =>
        new CategoryDiscountPayload(
            v.categoria as string,
            Number(v.cantidad),
            v.tipoDescuento as DiscountType,
            Number(v.valorDescuento)
        ),
};