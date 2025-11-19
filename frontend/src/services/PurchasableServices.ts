import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { ComboInput, ComboInputSchema, PriceUpdate, PriceUpdateSchema, ProductInput, ProductInputSchema, Purchasable, PurchasableSchema,} from "@/models/Purchasable";
import { useAccessTokenGetter } from "@/contexts/TokenContext.tsx";
import { ApiService } from "@/services/ApiServices";

export function usePurchasableMenu() {
    return useQuery({
        queryKey: ["purchasables"],
        queryFn: async (): Promise<Purchasable[]> => {
            const data = await ApiService.get<{ results: unknown[] }>("/purchasables");
            return PurchasableSchema.array().parse(data.results);
        },
    });
}

export function useCategories(): string[] {
    const purchasablesData = usePurchasableMenu();
    const categories = purchasablesData.data?.map((item) => item.category) || [];
    return [...new Set(categories)];
}

export function useCreateCombo() {
    const getAccessToken = useAccessTokenGetter();
    const qc = useQueryClient();

    return useMutation({
        mutationFn: async (input: ComboInput) => {
            const payload = ComboInputSchema.parse(input);
            return ApiService.authenticatedRequest(getAccessToken, "/purchasables/combos", {
                method: "POST",
                body: JSON.stringify(payload),
            });
        },
        onSuccess: () => qc.invalidateQueries({ queryKey: ["purchasables"] }),
    });
}

export function useCreateProduct() {
    const getAccessToken = useAccessTokenGetter();
    const qc = useQueryClient();

    return useMutation({
        mutationFn: async (input: ProductInput) => {
            const payload = ProductInputSchema.parse(input);
            return ApiService.authenticatedRequest(getAccessToken, "/purchasables/products", {
                method: "POST",
                body: JSON.stringify(payload),
            });
        },
        onSuccess: () => qc.invalidateQueries({ queryKey: ["purchasables"] }),
    });
}

export function useDeletePurchasable() {
    const getAccessToken = useAccessTokenGetter();
    const qc = useQueryClient();

    return useMutation({
        mutationFn: async (purchasableId: number) =>
            ApiService.authenticatedRequest(getAccessToken, `/purchasables/${purchasableId}`, { method: "DELETE" }),
        onSuccess: () => qc.invalidateQueries({ queryKey: ["purchasables"] }),
    });
}

export function useUpdatePurchasable() {
    const getAccessToken = useAccessTokenGetter();
    const qc = useQueryClient();

    return useMutation({
        mutationFn: async (payload: { id: number; data: PriceUpdate }) => {
            const parsed = PriceUpdateSchema.parse(payload.data);
            return ApiService.authenticatedRequest(getAccessToken, `/purchasables/${payload.id}`, {
                method: "PATCH",
                body: JSON.stringify(parsed),
            });
        },
        onSuccess: () => qc.invalidateQueries({ queryKey: ["purchasables"] }),
    });
}
