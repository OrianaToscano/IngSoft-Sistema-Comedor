import {
    PromoType,
    Operator,
    DiscountType,
    WeekDay,
    OperatorLabels,
    WeekDayLabels,
    TimeOperator, TimeOperatorLabels,
} from "@/config/constants/promo-elements.ts"
import {UserRole, UserRoleLabels} from "@/config/constants/roles.ts";
import {PaymentMethod, PaymentMethodLabels} from "@/config/constants/payment-methods.ts";

export abstract class BasePromoPayload {
    abstract type: PromoType
    abstract toReadable(purchasableNameById: (id: number | null) => string): string
}

export class BuyPurchasablePayload extends BasePromoPayload {
    type = PromoType.BUY_PURCHASABLE
    constructor(public purchasableId: number | null, public operator: Operator, public amount: number, public spends: number | null = null) {
        super()
    }
    toReadable(purchasableNameById: (id: number | null) => string): string {
        return `producto: ${purchasableNameById(this.purchasableId)}\ncondición: ${OperatorLabels[this.operator]}\ncantidad: ${this.amount}` + (this.spends ? `\ngasto mínimo: ${this.spends}` : "")
    }
}

export class BuyCategoryPayload extends BasePromoPayload {
    type = PromoType.BUY_CATEGORY
    constructor(public category: string, public operator: Operator, public amount: number, public spends: number | null = null) {
        super()
    }
    toReadable(): string {
        return `categoría: ${this.category}\ncondición: ${OperatorLabels[this.operator]}\ncantidad: ${this.amount}` + (this.spends ? `\ngasto mínimo: ${this.spends}` : "")
    }
}

export class SpendsTotalPricePayload extends BasePromoPayload {
    type = PromoType.SPENDS_TOTAL_PRICE
    constructor(public operator: Operator, public spends: number) {
        super()
    }
    toReadable(): string {
        return `condición: ${OperatorLabels[this.operator]}\nmonto: ${this.spends}`
    }
}

export class UserRolePayload extends BasePromoPayload {
    type = PromoType.USER_ROLE
    constructor(public role: UserRole) {
        super()
    }
    toReadable(): string {
        return `rol: ${UserRoleLabels[this.role]}`
    }
}

export class DayPayload extends BasePromoPayload {
    type = PromoType.DAY
    constructor(public day: WeekDay) {
        super()
    }
    toReadable(): string {
        return `día: ${WeekDayLabels[this.day]}`
    }
}

export class PaymentMethodPayload extends BasePromoPayload {
    type = PromoType.PAYMENT_METHOD
    constructor(public payment: PaymentMethod) {
        super()
    }
    toReadable(): string {
        return `método: ${PaymentMethodLabels[this.payment]}`
    }
}

export class UserMailPayload extends BasePromoPayload {
    type = PromoType.USER_MAIL
    constructor(public domain: string) {
        super()
    }
    toReadable(): string {
        return `dominio: ${this.domain}`
    }
}

export class TimePayload extends BasePromoPayload {
    type = PromoType.TIME
    constructor(public hour: number, public minute: number, public operator: TimeOperator) {
        super()
    }
    toReadable(): string {
        const horaFormateada = this.hour.toString().padStart(2, '0');
        const minutoFormateado = this.minute.toString().padStart(2, '0');
        return `condición: ${TimeOperatorLabels[this.operator]}\nhora: ${horaFormateada}:${minutoFormateado}`
    }
}

export class AddPurchasablePayload extends BasePromoPayload {
    type = PromoType.ADD_PURCHASABLE
    constructor(public purchasableId: number | null, public amount: number, public discountType: DiscountType, public discountValue: number) {
        super()
    }
    toReadable(purchasableNameById: (id: number | null) => string): string {
        const symbol = this.discountType === DiscountType.PERCENTAGE ? "%" : "$"
        return `agrega: ${purchasableNameById(this.purchasableId)}\ncantidad: ${this.amount}\ndescuento: ${this.discountValue}${symbol}`
    }
}

export class TotalDiscountPayload extends BasePromoPayload {
    type = PromoType.TOTAL_DISCOUNT
    constructor(public discountType: DiscountType, public discountValue: number) {
        super()
    }
    toReadable(): string {
        const symbol = this.discountType === DiscountType.PERCENTAGE ? "%" : "$"
        return `descuento total: ${this.discountValue}${symbol}`
    }
}

export class PurchasableDiscountPayload extends BasePromoPayload {
    type = PromoType.PURCHASABLE_DISCOUNT
    constructor(public purchasableId: number | null, public amount: number, public discountType: DiscountType, public discountValue: number) {
        super()
    }
    toReadable(purchasableNameById: (id: number | null) => string): string {
        const symbol = this.discountType === DiscountType.PERCENTAGE ? "%" : "$"
        return `producto: ${purchasableNameById(this.purchasableId)}\ncantidad: ${this.amount}\ndescuento: ${this.discountValue}${symbol}`
    }
}

export class CategoryDiscountPayload extends BasePromoPayload {
    type = PromoType.CATEGORY_DISCOUNT
    constructor(public category: string, public amount: number, public discountType: DiscountType, public discountValue: number) {
        super()
    }
    toReadable(): string {
        const symbol = this.discountType === DiscountType.PERCENTAGE ? "%" : "$"
        return `categoría: ${this.category}\ncantidad: ${this.amount}\ndescuento: ${this.discountValue}${symbol}`
    }
}
