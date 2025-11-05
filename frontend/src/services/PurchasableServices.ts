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
import {useAccessTokenGetter} from "@/contexts/TokenContext.tsx";
import {fetchApi} from "@/lib/api";


export function usePurchasableMenu() {
    return useQuery({
        queryKey: ["purchasables"],
        queryFn: async (): Promise<Purchasable[]> => {
            const url = `${BASE_API_URL}/purchasables`;
            const options = {
                method: "GET",
                headers: {
                    Accept: "application/json",
                },
            };
            const data = await fetchApi(url, options);
            return PurchasableSchema.array().parse(data.results);
        },
    });
}


export function useCategories() {
    const purchasablesData = usePurchasableMenu();
    const categories = purchasablesData.data?.map(item => item.category);
    return [...new Set(categories)];
}


export function useCreateCombo() {
    const getAccessToken = useAccessTokenGetter();
    const qc = useQueryClient();

    return useMutation({
        mutationFn: async (input: ComboInput) => {
            const payload = ComboInputSchema.parse(input);
            const url = `${BASE_API_URL}/purchasables/combos`;
            const options = {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                    Authorization: `Bearer ${await getAccessToken()}`,
                },
                body: JSON.stringify(payload),
            };
            return fetchApi(url, options)
        }, onSuccess: () => qc.invalidateQueries({queryKey: ["purchasables"]}),
    });
}


export function useCreateProduct() {
    const getAccessToken = useAccessTokenGetter();
    const qc = useQueryClient();

    return useMutation({
        mutationFn: async (input: ProductInput) => {
            const payload = ProductInputSchema.parse(input);
            const url = `${BASE_API_URL}/purchasables/products`;
            const options = {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                    Authorization: `Bearer ${await getAccessToken()}`,
                },
                body: JSON.stringify(payload),
            };
            return fetchApi(url, options);
        }, onSuccess: () => qc.invalidateQueries({queryKey: ["purchasables"]}),
    });
}


export function useDeletePurchasable() {
    const getAccessToken = useAccessTokenGetter();
    const qc = useQueryClient();

    return useMutation({
        mutationFn: async (purchasableId: number) => {
            const url = `${BASE_API_URL}/purchasables/${purchasableId}`;
            const options = {
                method: "DELETE",
                headers: {
                    Authorization: `Bearer ${await getAccessToken()}`,
                },
            };
            return fetchApi(url, options);
        }, onSuccess: () => qc.invalidateQueries({queryKey: ["purchasables"]}),
    });
}


export function useUpdatePurchasable() {
    const getAccessToken = useAccessTokenGetter();
    const qc = useQueryClient();

    return useMutation({
        mutationFn: async (payload: { id: number; data: PriceUpdate }) => {
            const parsed = PriceUpdateSchema.parse(payload.data);
            const url = `${BASE_API_URL}/purchasables/${payload.id}`;
            const options = {
                method: "PATCH",
                headers: {
                    "Content-Type": "application/json",
                    Authorization: `Bearer ${await getAccessToken()}`,
                },
                body: JSON.stringify(parsed),
            };
            return fetchApi(url, options);
        }, onSuccess: () => qc.invalidateQueries({queryKey: ["purchasables"]}),
    });
}
