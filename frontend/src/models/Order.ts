import {z} from "zod";

export const OrderCreateSchema = z.object({
    purchasables: z.array(z.object({id: z.number().int(), name: z.string(), amount: z.number().int().min(1,"Cantidad no puede ser menor que 1")})),
    total: z.number(),
    username: z.string()
});

export type OrderCreate = z.infer<typeof OrderCreateSchema>;
