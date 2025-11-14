import {useMutation, useQuery, useQueryClient} from "@tanstack/react-query";
import {useAccessTokenGetter} from "@/contexts/TokenContext";
import {ApiService} from "@/services/ApiServices";
import {OrderCreate} from "@/models/Order";
import {PaymentMethod} from "@/config/constants/payment-methods";
import {OrderComparison, OrderComparisonSchema, Promo, PromoSchema, PromoApply, PromoInput, PromoInputSchema, PromoShow, PromoShowSchema} from "@/models/Promo";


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

export function useValidPromotions() {
    const getAccessToken = useAccessTokenGetter();

    return useMutation({
        mutationFn: async (order: OrderCreate): Promise<PromoShow[]> => {
            const data = await ApiService.authenticatedRequest<{ results: PromoShow[] }>(
                getAccessToken,
                "/promos/applicables",
                {
                    method: "POST",
                    body: JSON.stringify(order),
                }
            );
            return PromoShowSchema.array().parse(data.results);
        },
    });
}

export function useApplyPromotions() {
    const getAccessToken = useAccessTokenGetter();

    return useMutation({
        mutationFn: async ({order, promoIds, paymentMethod,}: { order: OrderCreate; promoIds: number[]; paymentMethod: PaymentMethod; }):
            Promise<OrderComparison> => {
            const promoApplyDTO: PromoApply = { order, paymentMethod, promoIds, };

            const data = await ApiService.authenticatedRequest<{ results: OrderComparison }>(
                getAccessToken,
                "/promos",
                {
                    method: "PUT",
                    body: JSON.stringify(promoApplyDTO),
                }
            );
            return OrderComparisonSchema.parse(data.results);
        },
    });
}