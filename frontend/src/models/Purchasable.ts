import {z} from "zod";

export const PurchasableSchema = z.object({
    id: z.number(),
    name: z.string(),
    description: z.string(),
    category: z.string(),
    price: z.float64(),
    available: z.boolean()
});

export type Purchasable = z.infer<typeof PurchasableSchema>;