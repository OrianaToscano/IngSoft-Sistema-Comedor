import {useMutation, useQuery, useQueryClient} from "@tanstack/react-query";
import {BASE_API_URL} from "@/config/app-query-client";
import {
    ComboInput,
    ComboInputSchema,
    PriceUpdate,
    PriceUpdateSchema,
    ProductInput,
    ProductInputSchema,
    Purchasable,
    PurchasableSchema,
} from "@/models/Purchasable";
import {useAccessTokenGetter, useHandleResponse} from "@/services/TokenContext";

export function usePurchasableMenu() {
    const getAccessToken = useAccessTokenGetter();
    const handleResponse = useHandleResponse();

    return useQuery({
        queryKey: ["purchasables"], queryFn: async (): Promise<Purchasable[]> => {
            const response = await fetch(`${BASE_API_URL}/purchasables`, {
                method: "GET", headers: {
                    Accept: "application/json", Authorization: `Bearer ${await getAccessToken()}`,
                },
            });

            return handleResponse(response, (json: any) => PurchasableSchema.array().parse(json));
        },
    });
}

export const useCategories = () => {
    const purchasablesData = usePurchasableMenu();
    const categories = purchasablesData.data?.map(item => item.category);
    return [...new Set(categories)];
};

export const useCreateCombo = () => {
    const getAccessToken = useAccessTokenGetter();
    const qc = useQueryClient();

    return useMutation({
        mutationFn: async (input: ComboInput) => {
            const payload = ComboInputSchema.parse(input);

            const response = await fetch(`${BASE_API_URL}/purchasables/combos`, {
                method: "POST", headers: {
                    "Content-Type": "application/json", Authorization: `Bearer ${await getAccessToken()}`,
                }, body: JSON.stringify(payload),
            });

            if (!response.ok) {
                const errorBody = await response.json().catch(() => null);

                if (errorBody) {
                    throw new Error(errorBody.message || `Error ${response.status}: ${JSON.stringify(errorBody)}`);
                }

                throw new Error(`Error de red o servidor: HTTP ${response.status} (${response.statusText})`);
            }

            return response.json();
        }, onSuccess: () => qc.invalidateQueries({queryKey: ["purchasables"]}),
    });
};

export const useCreateProduct = () => {
    const getAccessToken = useAccessTokenGetter();
    const qc = useQueryClient();

    return useMutation({
        mutationFn: async (input: ProductInput) => {
            const payload = ProductInputSchema.parse(input);

            const response = await fetch(`${BASE_API_URL}/purchasables/products`, {
                method: "POST", headers: {
                    "Content-Type": "application/json", Authorization: `Bearer ${await getAccessToken()}`,
                }, body: JSON.stringify(payload),
            });

            if (!response.ok) {
                const errorBody = await response.json().catch(() => null);

                if (errorBody) {
                    throw new Error(errorBody.message || `Error ${response.status}: ${JSON.stringify(errorBody)}`);
                }

                throw new Error(`Error de red o servidor: HTTP ${response.status} (${response.statusText})`);
            }

            return response.json();
        }, onSuccess: () => qc.invalidateQueries({queryKey: ["purchasables"]}),
    });
};

export const useDeletePurchasable = () => {
    const getAccessToken = useAccessTokenGetter();
    const handleResponse = useHandleResponse();
    const qc = useQueryClient();

    return useMutation({
        mutationFn: async (purchasableId: number) => {
            const response = await fetch(`${BASE_API_URL}/purchasables/${purchasableId}`, {
                method: "DELETE", headers: {
                    Authorization: `Bearer ${await getAccessToken()}`,
                },
            });

            if (response.status === 204) {
                return null;
            }

            return handleResponse(response, (json: any) => json);
        }, onSuccess: () => qc.invalidateQueries({queryKey: ["purchasables"]}),
    });
};

export const useUpdatePurchasable = () => {
    const getAccessToken = useAccessTokenGetter();
    const handleResponse = useHandleResponse();
    const qc = useQueryClient();

    return useMutation({
        mutationFn: async (payload: { id: number; data: PriceUpdate }) => {
            const parsed = PriceUpdateSchema.parse(payload.data);

            const response = await fetch(`${BASE_API_URL}/purchasables/${payload.id}`, {
                method: "PATCH", headers: {
                    "Content-Type": "application/json", Authorization: `Bearer ${await getAccessToken()}`,
                }, body: JSON.stringify(parsed),
            });

            return handleResponse(response, (json: any) => PurchasableSchema.parse(json));
        }, onSuccess: () => qc.invalidateQueries({queryKey: ["purchasables"]}),
    });
};
