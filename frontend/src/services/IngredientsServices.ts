import {useQuery} from "@tanstack/react-query";
import {BASE_API_URL} from "@/config/app-query-client";
import {Ingredient, IngredientSchema} from "@/models/Ingredient.ts";

export function useIngredientStock() {
    return useQuery({
        queryKey: ["ingredients"],
        queryFn: async (): Promise<Ingredient[]> => {
            const response = await fetch(BASE_API_URL + "/ingredients", {
                method: "GET",
                headers: {
                    Accept: "application/json",
                },
            });

            if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}`);
            }

            return IngredientSchema.array().parse(await response.json());
        },
    });
}