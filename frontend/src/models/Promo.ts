import {z} from "zod";
import {DiscountType, Operator, WeekDay} from "@/config/constants/promo-elements.ts";
import {UserRole} from "@/config/constants/roles.ts";
import {PaymentMethod} from "@/config/constants/payment-methods.ts";
import {OrderCreateSchema} from "@/models/Order.ts";
import {PurchasableSchema} from "@/models/Purchasable.ts";


export const BuyCategoryConditionSchema = z.object({
    type: z.literal("BUY_CATEGORY"),
    category: z.string(),
    operator: z.nativeEnum(Operator),
    amount: z.number().int().positive(),
    spends: z.number().positive().nullable().optional(),
});

export const BuyPurchasableConditionSchema = z.object({
    type: z.literal("BUY_PURCHASABLE"),
    purchasableId: z.number().int().positive(),
    operator: z.nativeEnum(Operator),
    amount: z.number().int().positive(),
    spends: z.number().positive().nullable().optional(),
});

export const SpendsTotalPriceConditionSchema = z.object({
    type: z.literal("SPENDS_TOTAL_PRICE"),
    operator: z.nativeEnum(Operator),
    spends: z.number().positive(),
});

export const UserRoleConditionSchema = z.object({
    type: z.literal("USER_ROLE"),
    role: z.nativeEnum(UserRole),
});

export const DayConditionSchema = z.object({
    type: z.literal("DAY"),
    day: z.nativeEnum(WeekDay),
});

export const PaymentMethodConditionSchema = z.object({
    type: z.literal("PAYMENT_METHOD"),
    payment: z.nativeEnum(PaymentMethod),
});

export const UserMailConditionSchema = z.object({
    type: z.literal("USER_MAIL"),
    domain: z.email().or(z.string().regex(/^@/)), // Acepta email completo o solo dominio
});

export const ConditionSchema = z.discriminatedUnion("type", [
    BuyCategoryConditionSchema,
    BuyPurchasableConditionSchema,
    SpendsTotalPriceConditionSchema,
    UserRoleConditionSchema,
    DayConditionSchema,
    PaymentMethodConditionSchema,
    UserMailConditionSchema,
]);

export const AddPurchasableActionSchema = z.object({
    type: z.literal("ADD_PURCHASABLE"),
    purchasableId: z.number().int().positive(),
    amount: z.number().int().positive(),
    discountType: z.nativeEnum(DiscountType),
    discountValue: z.number().min(0),
});

export const TotalDiscountActionSchema = z.object({
    type: z.literal("TOTAL_DISCOUNT"),
    discountType: z.nativeEnum(DiscountType),
    discountValue: z.number().min(0),
});

export const PurchasableDiscountActionSchema = z.object({
    type: z.literal("PURCHASABLE_DISCOUNT"),
    purchasableId: z.number().int().positive(),
    amount: z.number().int().positive(),
    discountType: z.nativeEnum(DiscountType),
    discountValue: z.number().min(0),
});

export const CategoryDiscountActionSchema = z.object({
    type: z.literal("CATEGORY_DISCOUNT"),
    category: z.string(),
    amount: z.number().int().positive(),
    discountType: z.nativeEnum(DiscountType),
    discountValue: z.number().min(0),
});

export const ActionSchema = z.discriminatedUnion("type", [
    AddPurchasableActionSchema,
    TotalDiscountActionSchema,
    PurchasableDiscountActionSchema,
    CategoryDiscountActionSchema,
]);

export const PromoSchema = z.object({
    id: z.number().int().positive(),
    name: z.string().min(1),
    description: z.string().min(1),
    conditions: z.array(ConditionSchema),
    actions: z.array(ActionSchema),
    active: z.boolean().optional(),
});
export type Promo = z.infer<typeof PromoSchema>;

export const PromoInputSchema = z.object({
    name: z.string().min(1, "El nombre es obligatorio"),
    description: z.string().min(1, "La descripción es obligatoria"),
    conditions: z.array(ConditionSchema).min(1, "Debe tener al menos una condición"),
    actions: z.array(ActionSchema).min(1, "Debe tener al menos una acción"),
});
export type PromoInput = z.infer<typeof PromoInputSchema>;

export const PromoShowSchema = z.object({
    id: z.number().int().positive(),
    name: z.string().min(1),
    description: z.string().min(1),
    active: z.boolean()
});
export type PromoShow = z.infer<typeof PromoShowSchema>;

export const OrderItemComparisonSchema = z.object ({
    purchasableDTO: PurchasableSchema,
    currentAmount: z.number(),
    originalAmount: z.number(),
    currentTotalPrice: z.number(),
    originalTotalPrice: z.number()
});

export const OrderComparisonSchema = z.object ({
    newOrder: OrderCreateSchema,
    newTotal: z.number(),
    oldTotal: z.number(),
    items: z.array(OrderItemComparisonSchema)
});
export type OrderComparison = z.infer<typeof OrderComparisonSchema>

export const PromoApplySchema = z.object ({
    order: OrderCreateSchema,
    paymentMethod: z.string(),
    promoIds: z.number().array()
})
export type PromoApply = z.infer<typeof PromoApplySchema>

export const PromoAppliedResultSchema = z.object({
    order: OrderComparisonSchema,
    promosNotApplied: PromoShowSchema.array()
})
export type PromoAppliedResult = z.infer<typeof PromoAppliedResultSchema>