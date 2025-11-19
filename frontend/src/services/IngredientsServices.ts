import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import {Ingredient, IngredientSchema, IngredientInput, IngredientInputSchema, IngredientStockUpdate, IngredientStockUpdateSchema,} from "@/models/Ingredient";
import { useAccessTokenGetter } from "@/contexts/TokenContext.tsx";
import { ApiService } from "@/services/ApiServices";

export function useIngredientStock() {
    const getAccessToken = useAccessTokenGetter();

    return useQuery({
        queryKey: ["ingredients"],
        queryFn: async (): Promise<Ingredient[]> => {
            const data = await ApiService.authenticatedRequest<{ results: unknown[] }>(
                getAccessToken,
                "/ingredients",
                { method: "GET" }
            );
            return IngredientSchema.array().parse(data.results);
        },
    });
}

export function useCreateIngredient() {
    const getAccessToken = useAccessTokenGetter();
    const qc = useQueryClient();

    return useMutation({
        mutationFn: async (input: IngredientInput) => {
            const payload = IngredientInputSchema.parse(input);
            return ApiService.authenticatedRequest(
                getAccessToken,
                "/ingredients",
                { method: "POST", body: JSON.stringify(payload) }
            );
        },
        onSuccess: () => qc.invalidateQueries({ queryKey: ["ingredients"] }),
    });
}

export function useDeleteIngredient() {
    const getAccessToken = useAccessTokenGetter();
    const qc = useQueryClient();

    return useMutation({
        mutationFn: async (ingredientId: number) =>
            ApiService.authenticatedRequest(getAccessToken, `/ingredients/${ingredientId}`, { method: "DELETE" }),
        onSuccess: () => qc.invalidateQueries({ queryKey: ["ingredients"] }),
    });
}

export function useUpdateIngredient() {
    const getAccessToken = useAccessTokenGetter();
    const qc = useQueryClient();

    return useMutation({
        mutationFn: async (payload: { id: number; data: IngredientStockUpdate }) => {
            const parsed = IngredientStockUpdateSchema.parse(payload.data);
            return ApiService.authenticatedRequest(
                getAccessToken,
                `/ingredients/${payload.id}`,
                { method: "PATCH", body: JSON.stringify(parsed) }
            );
        },
        onSuccess: () => qc.invalidateQueries({ queryKey: ["ingredients"] }),
    });
}
