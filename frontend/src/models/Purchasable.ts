import {z} from "zod";


export const PurchasableSchema = z.object({
    id: z.number(),
    name: z.string(),
    description: z.string(),
    category: z.string(),
    price: z.float64(),
    photoUrl: z.url(),
    available: z.number().int()
});

export type Purchasable = z.infer<typeof PurchasableSchema>;

export const ProductInputSchema = z.object({
    name: z.string(),
    description: z.string(),
    category: z.string(),
    price: z.number().min(0, "El precio debe ser mayor o igual a cero."),
    ingredients: z.array(z.object({ingredientId: z.number().int(), neededAmount: z.number().int()})),
    photoUrl: z.url()
});

export type ProductInput = z.infer<typeof ProductInputSchema>;

export const ComboInputSchema = z.object({
    name: z.string(),
    description: z.string(),
    category: z.string(),
    price: z.number().min(0, "El precio debe ser mayor o igual a cero."),
    products: z.array(z.object({productId: z.number().int(), neededAmount: z.number().int()})),
    photoUrl: z.url()
});

export type ComboInput = z.infer<typeof ComboInputSchema>;

export const PriceUpdateSchema = z.object({
    newPrice: z.number().min(0, "El precio debe ser mayor o igual a cero.")
}).strict();

export type PriceUpdate = z.infer<typeof PriceUpdateSchema>;

export const SimplePurchasableSchema = z.object({
    id: z.number(),
    name: z.string(),
    amount: z.number()
})