import {useQuery} from "@tanstack/react-query";
import {BASE_API_URL} from "@/config/app-query-client";
import {Ingredient, IngredientSchema} from "@/models/Ingredient.ts";
import { useAccessTokenGetter, useHandleResponse } from "@/services/TokenContext";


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