import {z} from "zod";
import {SimpleUserSchema} from "@/models/User";
import {SimplePurchasableSchema} from "@/models/Purchasable.ts";


export const OrderCreateSchema = z.object({
    purchasables: z.array(
        z.object({
            id: z.number().int(),
            name: z.string(),
            amount: z.number().int().min(1, "Cantidad no puede ser menor que 1"),
        }),
    ),
    total: z.number(),
    username: z.string()
});

export type OrderCreate = z.infer<typeof OrderCreateSchema>;


export const OrderStatusSchema = z.enum(["PENDING", "ACCEPTED", "PREPARING", "COMPLETED", "DELIVERED", "CANCELED",]);

export type OrderStatus = z.infer<typeof OrderStatusSchema>;

// TODO: pendiente de revisión (adaptar al DTO del backend)
export const OrderSchema = z.object({
    id: z.number(),
    state: OrderStatusSchema,
    user: SimpleUserSchema,
    employee: SimpleUserSchema.nullish(),
    total: z.number(),
    acceptedAt: z.iso.datetime({offset: true}).nullish(),
    completedAt: z.iso.datetime({offset: true}).nullish(),
    purchasables: SimplePurchasableSchema.array()
});

export type Order = z.infer<typeof OrderSchema>;
