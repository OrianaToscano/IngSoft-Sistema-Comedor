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
