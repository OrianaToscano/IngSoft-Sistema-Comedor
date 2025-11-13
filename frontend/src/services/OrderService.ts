import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { Order, OrderCreate, OrderCreateSchema, OrderSchema } from "@/models/Order";
import { useMemo } from "react";
import { useAuth } from "@/hooks/use-auth";
import { STATE_PENDING, STATE_DELIVERED, STATE_CANCELED } from "@/config/constants/order-state.ts";
import { useAccessTokenGetter } from "@/contexts/TokenContext.tsx";
import { ApiService } from "@/services/ApiServices";

export function useCreateOrder() {
    const getAccessToken = useAccessTokenGetter();
    const qc = useQueryClient();

    return useMutation({
        mutationFn: async (input: OrderCreate) => {
            const payload = OrderCreateSchema.parse(input);
            return ApiService.authenticatedRequest(getAccessToken, "/orders", {
                method: "POST",
                body: JSON.stringify(payload),
            });
        },
        onSuccess: () => {
            qc.invalidateQueries({queryKey: ["orders"]}).then(() =>
                qc.invalidateQueries({ queryKey: ["userProfile"] })
            );
        },
    });
}

export function useGetAllOrders() {
    const getAccessToken = useAccessTokenGetter();

    return useQuery({
        queryKey: ["orders"],
        queryFn: async (): Promise<Order[]> => {
            const data = await ApiService.authenticatedRequest<{ results: unknown[] }>(
                getAccessToken,
                "/orders",
                { method: "GET" }
            );
            return OrderSchema.array().parse(data.results);
        },
    });
}

export function useGetMyOrders() {
    const { data: allOrders, isLoading: isLoadingAll } = useGetAllOrders();
    const { user: currentUser, isLoading: isLoadingAuth } = useAuth();

    return {
        data: useMemo(() => {
            if (!allOrders || !currentUser) return [];
            return allOrders.filter(
                (order) =>
                    !(order.state === STATE_CANCELED || order.state === STATE_DELIVERED) &&
                    order.employee?.username === currentUser.username
            );
        }, [allOrders, currentUser]),
        isLoading: isLoadingAll || isLoadingAuth,
    };
}

export function useGetOtherOrders() {
    const { data: allOrders, isLoading: isLoadingAll } = useGetAllOrders();
    const { user: currentUser, isLoading: isLoadingAuth } = useAuth();

    return {
        data: useMemo(() => {
            if (!allOrders || !currentUser) return [];
            return allOrders.filter((order) => order.state === STATE_PENDING && !order.employee);
        }, [allOrders, currentUser]),
        isLoading: isLoadingAll || isLoadingAuth,
    };
}

export function useGetLogOrders() {
    const { data: allOrders, isLoading: isLoadingAll } = useGetAllOrders();

    return {
        data: useMemo(() => {
            if (!allOrders) return [];
            return allOrders.filter((order) => order.state === STATE_CANCELED || order.state === STATE_DELIVERED);
        }, [allOrders]),
        isLoading: isLoadingAll,
    };
}

export function useGetCurrentUserOrders() {
    const { data: allOrders, isLoading: isLoadingAll } = useGetAllOrders();
    const { user: currentUser, isLoading: isLoadingAuth } = useAuth();

    return {
        data: useMemo(() => {
            if (!allOrders || !currentUser) return [];
            return allOrders.filter((order) => order.user.username === currentUser.username);
        }, [allOrders, currentUser]),
        isLoading: isLoadingAll || isLoadingAuth,
    };
}

export function useGetCurrentUserActiveOrders() {
    const { data: allOrders, isLoading: isLoadingAll } = useGetAllOrders();
    const { user: currentUser, isLoading: isLoadingAuth } = useAuth();

    return {
        data: useMemo(() => {
            if (!allOrders || !currentUser) return [];
            return allOrders.filter(
                (order) =>
                    order.user.username === currentUser.username &&
                    !(order.state === STATE_CANCELED || order.state === STATE_DELIVERED)
            );
        }, [allOrders, currentUser]),
        isLoading: isLoadingAll || isLoadingAuth,
    };
}

export function useGetCurrentUserHistoricalOrders() {
    const { data: allOrders, isLoading: isLoadingAll } = useGetAllOrders();
    const { user: currentUser, isLoading: isLoadingAuth } = useAuth();

    return {
        data: useMemo(() => {
            if (!allOrders || !currentUser) return [];
            return allOrders.filter(
                (order) =>
                    order.user.username === currentUser.username &&
                    (order.state === STATE_CANCELED || order.state === STATE_DELIVERED)
            );
        }, [allOrders, currentUser]),
        isLoading: isLoadingAll || isLoadingAuth,
    };
}

export function useUpdateOrderState() {
    const getAccessToken = useAccessTokenGetter();
    const qc = useQueryClient();

    return useMutation({
        mutationFn: async (orderId: number) =>
            ApiService.authenticatedRequest(getAccessToken, `/orders/${orderId}`, { method: "PATCH" }),
        onSettled: () => qc.invalidateQueries({ queryKey: ["orders"] }),
    });
}

export function useCancelOrder() {
    const getAccessToken = useAccessTokenGetter();
    const qc = useQueryClient();

    return useMutation({
        mutationFn: async (orderId: number) =>
            ApiService.authenticatedRequest(getAccessToken, `/orders/${orderId}`, { method: "DELETE" }),
        onSuccess: () => {
            qc.invalidateQueries({queryKey: ["orders"]}).then(() => qc.invalidateQueries({ queryKey: ["userProfile"] }));
        },
    });
}
