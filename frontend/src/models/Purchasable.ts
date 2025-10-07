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

export const ProductInputSchema = PurchasableSchema.omit({
    id: true, available: true
}).extend({
    ingredients: z.array(z.object({ingredientId: z.number().int(), neededAmount: z.number().int()})),
});

export type ProductInput = z.infer<typeof ProductInputSchema>;

export const ComboInputSchema = PurchasableSchema.omit({
    id: true, available: true
}).extend({
    products: z.array(z.object({productId: z.number().int(), neededAmount: z.number().int()}))
});

export type ComboInput = z.infer<typeof ComboInputSchema>;

export const PriceUpdateSchema = z.object({
    newPrice: z.number().min(0, "El precio debe ser mayor o igual a cero.")
}).strict();

export type PriceUpdate = z.infer<typeof PriceUpdateSchema>;
