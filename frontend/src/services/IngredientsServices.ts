import {useMutation, useQuery, useQueryClient} from "@tanstack/react-query";
import {BASE_API_URL} from "@/config/app-query-client";
import {Ingredient, IngredientInput, IngredientInputSchema, IngredientSchema} from "@/models/Ingredient.ts";
import {useAccessTokenGetter, useHandleResponse} from "@/services/TokenContext";


export function useIngredientStock() {
    const getAccessToken = useAccessTokenGetter();
    const handleResponse = useHandleResponse();

    return useQuery({
        queryKey: ["ingredients"],
        queryFn: async (): Promise<Ingredient[]> => {
            const response = await fetch(BASE_API_URL + "/ingredients", {
                method: "GET",
                headers: {
                    Accept: "application/json",
                    Authorization: `Bearer ${await getAccessToken()}`,
                },
            });

            if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}`);
            }

            return handleResponse(response, (json) => IngredientSchema.array().parse(json));
        },
    });
}


export function useCreateIngredient() {
    const getAccessToken = useAccessTokenGetter();
    const qc = useQueryClient();

    return useMutation({
        mutationFn: async (input: IngredientInput) => {
            const payload = IngredientInputSchema.parse(input);

            const response = await fetch(`${BASE_API_URL}/ingredients`, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                    Authorization: `Bearer ${await getAccessToken()}`,
                },
                body: JSON.stringify(payload),
            });

            await evaluateResponse(response);

            return response.json();
        }, onSuccess: () => qc.invalidateQueries({queryKey: ["ingredients"]}),
    });
}

export function useDeleteIngredient  ()  {
    const getAccessToken = useAccessTokenGetter();
    const qc = useQueryClient();

    return useMutation({
        mutationFn: async (ingredientId: number) => {
            const response = await fetch(`${BASE_API_URL}/ingredients/${ingredientId}`, {
                method: "DELETE", headers: {
                    Authorization: `Bearer ${await getAccessToken()}`,
                },
            });

            if (response.status === 204) {
                return null;
            }

            return response.json();
        }, onSuccess: () => qc.invalidateQueries({queryKey: ["ingredients"]}),
    });
}

async function evaluateResponse(response: Response) {
    if (!response.ok) {
        const errorBody = await response.json().catch(() => null);

        if (errorBody) {
            throw new Error(errorBody.message || `Error ${response.status}: ${JSON.stringify(errorBody)}`);
        }

        throw new Error(`Error de red o servidor: HTTP ${response.status} (${response.statusText})`);
    }
}
