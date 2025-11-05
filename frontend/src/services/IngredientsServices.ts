import {useMutation, useQuery, useQueryClient} from "@tanstack/react-query";
import {BASE_API_URL} from "@/config/app-query-client";
import {
    Ingredient,
    IngredientInput,
    IngredientInputSchema,
    IngredientSchema,
    IngredientStockUpdate,
    IngredientStockUpdateSchema
} from "@/models/Ingredient";
import {useAccessTokenGetter} from "@/contexts/TokenContext.tsx";
import {fetchApi} from "@/lib/api";


export function useIngredientStock() {
    const getAccessToken = useAccessTokenGetter();

    return useQuery({
        queryKey: ["ingredients"],
        queryFn: async (): Promise<Ingredient[]> => {
            const url = `${BASE_API_URL}/ingredients`;
            const options = {
                method: "GET",
                headers: {
                    Accept: "application/json",
                    Authorization: `Bearer ${await getAccessToken()}`,
                },
            };
            const data = await fetchApi(url, options);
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
            const url = `${BASE_API_URL}/ingredients`;
            const options = {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                    Authorization: `Bearer ${await getAccessToken()}`,
                },
                body: JSON.stringify(payload),
            };
            return fetchApi(url, options);
        }, onSuccess: () => qc.invalidateQueries({queryKey: ["ingredients"]}),
    });
}


export function useDeleteIngredient() {
    const getAccessToken = useAccessTokenGetter();
    const qc = useQueryClient();

    return useMutation({
        mutationFn: async (ingredientId: number) => {
            const url = `${BASE_API_URL}/ingredients/${ingredientId}`;
            const options = {
                method: "DELETE",
                headers: {
                    Authorization: `Bearer ${await getAccessToken()}`,
                },
            };
            return fetchApi(url, options);
        }, onSuccess: () => qc.invalidateQueries({queryKey: ["ingredients"]}),
    });
}


export function useUpdateIngredient() {
    const getAccessToken = useAccessTokenGetter();
    const qc = useQueryClient();

    return useMutation({
        mutationFn: async (payload: { id: number; data: IngredientStockUpdate }) => {
            const parsed = IngredientStockUpdateSchema.parse(payload.data);
            const url = `${BASE_API_URL}/ingredients/${payload.id}`;
            const options = {
                method: "PATCH",
                headers: {
                    "Content-Type": "application/json",
                    Authorization: `Bearer ${await getAccessToken()}`,
                },
                body: JSON.stringify(parsed),
            };
            return fetchApi(url, options);
        }, onSuccess: () => qc.invalidateQueries({queryKey: ["ingredients"]}),
    });
}
