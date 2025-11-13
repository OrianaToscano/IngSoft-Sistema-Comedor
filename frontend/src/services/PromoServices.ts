import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import {Promo, PromoSchema, PromoInput, PromoInputSchema,} from "@/models/Promo";
import { useAccessTokenGetter } from "@/contexts/TokenContext.tsx";
import { ApiService } from "@/services/ApiServices";

export function usePromos() {
    const getAccessToken = useAccessTokenGetter();

    return useQuery({
        queryKey: ["promos"],
        queryFn: async (): Promise<Promo[]> => {
            const data = await ApiService.authenticatedRequest<{ results: unknown[] }>(
                getAccessToken,
                "/promos",
                { method: "GET" }
            );
            return PromoSchema.array().parse(data.results);
        },
    });
}

export function usePromo(id: number) {
    const getAccessToken = useAccessTokenGetter();

    return useQuery({
        queryKey: ["promos", id],
        queryFn: async (): Promise<Promo> => {
            const data = await ApiService.authenticatedRequest<unknown>(
                getAccessToken,
                `/promos/${id}`,
                { method: "GET" }
            );
            return PromoSchema.parse(data);
        },
        enabled: !!id,
    });
}

export function useCreatePromo() {
    const getAccessToken = useAccessTokenGetter();
    const qc = useQueryClient();

    return useMutation({
        mutationFn: async (input: PromoInput) => {
            const payload = PromoInputSchema.parse(input);
            return ApiService.authenticatedRequest<Promo>(
                getAccessToken,
                "/promos",
                { method: "POST", body: JSON.stringify(payload) }
            );
        },
        onSuccess: () => {
            qc.invalidateQueries({ queryKey: ["promos"] });
        },
    });
}

export function useDeletePromo() {
    const getAccessToken = useAccessTokenGetter();
    const qc = useQueryClient();

    return useMutation({
        mutationFn: async (promoId: number) =>
            ApiService.authenticatedRequest(
                getAccessToken,
                `/promos/${promoId}`,
                { method: "DELETE" }
            ),
        onSuccess: () => {
            qc.invalidateQueries({ queryKey: ["promos"] });
        },
    });
}
