import {z} from "zod";
import {SimpleUserSchema} from "@/models/User";
import {SimplePurchasableSchema} from "@/models/Purchasable";
import {STATE_CANCELED, STATE_COMPLETED, STATE_DELIVERED, STATE_PENDING, STATE_PREPARING,} from "@/config/constants/order-state.ts";


export const OrderCreateSchema = z.object({
    purchasables: z.array(
        z.object({
            id: z.number().int(),
            name: z.string(),
            amount: z.number().int().min(1, "Cantidad no puede ser menor que 1"),
        }),
    ),
    total: z.number(),
    paymentMethod: z.string()
});

export type OrderCreate = z.infer<typeof OrderCreateSchema>;


export const OrderStateSchema = z.enum([STATE_PENDING, STATE_PREPARING, STATE_COMPLETED, STATE_DELIVERED, STATE_CANCELED]);

export type OrderState = z.infer<typeof OrderStateSchema>;


export const OrderSchema = z.object({
    id: z.number(),
    state: OrderStateSchema,
    user: SimpleUserSchema,
    employee: SimpleUserSchema.nullish(),
    total: z.number(),
    acceptedAt: z.string().nullish(),
    completedAt: z.string().nullish(),
    purchasables: SimplePurchasableSchema.array()
});

export type Order = z.infer<typeof OrderSchema>;
