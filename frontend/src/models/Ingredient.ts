import {z} from "zod";

export const IngredientSchema = z.object({
    id: z.number(),
    name: z.string(),
    stock: z.number(),
    unit: z.string(),
    minimumStock: z.number()
});

export type Ingredient = z.infer<typeof IngredientSchema>;

export const IngredientInputSchema = IngredientSchema.omit({id: true});

export type IngredientInput = z.infer<typeof IngredientInputSchema>;

export const IngredientStockUpdateSchema = z.object({
    stock: z.number().min(0, "El stock debe ser mayor o igual a cero")
}).strict();

export type IngredientStockUpdate = z.infer<typeof IngredientStockUpdateSchema>;
