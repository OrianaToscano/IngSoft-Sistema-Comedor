import {useMutation, useQuery, useQueryClient} from "@tanstack/react-query";
import {useAccessTokenGetter} from "@/contexts/TokenContext";
import {ApiService} from "@/services/ApiServices";
import {OrderCreate} from "@/models/Order";
import {PaymentMethod} from "@/config/constants/payment-methods";
import {Promo, PromoApply, PromoInput, PromoInputSchema, PromoAppliedResult, PromoShow, PromoShowSchema, PromoAppliedResultSchema} from "@/models/Promo";


export function useGetPromos() {
    return useQuery({
        queryKey: ["promos"],
        queryFn: async (): Promise<PromoShow[]> => {
            const data = await ApiService.get<{ results: unknown[] }>(
                "/promos",
            );
            return PromoShowSchema.array().parse(data.results);
        },
    });
}

export function useGetPromosAdmin() {
    const getAccessToken = useAccessTokenGetter();

    return useQuery({
        queryKey: ["promos_admin"],
        queryFn: async (): Promise<PromoShow[]> => {
            const data = await ApiService.authenticatedRequest<{ results: PromoShow[] }>(
                getAccessToken,
                "/promos/admin",
                {method: "GET"}
            );
            return PromoShowSchema.array().parse(data.results);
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

export function useChangePromoStatus() {
    const getAccessToken = useAccessTokenGetter();
    const qc = useQueryClient();

    return useMutation({
        mutationFn: async (promoId: number) =>
            ApiService.authenticatedRequest(getAccessToken, `/promos/${promoId}`, { method: "PATCH" }),
        onSuccess: () => {
            qc.invalidateQueries({queryKey: ["promos_admin"]}).then(() =>
            qc.invalidateQueries({queryKey: ["promos"]}));
        },
    });
}

export function useValidPromotions() {
    const getAccessToken = useAccessTokenGetter();

    return useMutation({
        mutationFn: async ({order}: { order: OrderCreate}): Promise<PromoShow[]> => {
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
            Promise<PromoAppliedResult> => {
            const promoApplyDTO: PromoApply = { order, paymentMethod, promoIds, };

            const data = await ApiService.authenticatedRequest<{ results: PromoAppliedResult }>(
                getAccessToken,
                "/promos",
                {
                    method: "PUT",
                    body: JSON.stringify(promoApplyDTO),
                }
            );
            return PromoAppliedResultSchema.parse(data.results);
        },
    });
}