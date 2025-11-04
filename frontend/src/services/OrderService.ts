import {useMutation, useQuery, useQueryClient} from "@tanstack/react-query";
import {BASE_API_URL} from "@/config/app-query-client";
import {Order, OrderCreate, OrderCreateSchema, OrderSchema} from "@/models/Order";
import {useAccessTokenGetter} from "@/contexts/TokenContext.tsx";
import {fetchApi} from "@/lib/api";
import {useMemo} from "react";
import {useAuth} from "@/hooks/use-auth";
import {
    STATE_PENDING,
    STATE_DELIVERED,
    STATE_CANCELED
} from "@/config/order-state";


export function useCreateOrder() {
    const getAccessToken = useAccessTokenGetter();
    const qc = useQueryClient();

    return useMutation({
        mutationFn: async (input: OrderCreate) => {
            const payload = OrderCreateSchema.parse(input);
            const url = `${BASE_API_URL}/orders`;
            const options = {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                    Authorization: `Bearer ${await getAccessToken()}`,
                },
                body: JSON.stringify(payload),
            };
            return fetchApi(url, options);
        }, onSuccess: () => qc.invalidateQueries({queryKey: ["orders"]}),
    });
}

export function useGetAllOrders() {
    const getAccessToken = useAccessTokenGetter();

    return useQuery({
        queryKey: ["orders"],
        queryFn: async (): Promise<Order[]> => {
            const url = `${BASE_API_URL}/orders`;
            const options = {
                method: "GET", headers: {
                    Accept: "application/json", Authorization: `Bearer ${await getAccessToken()}`,
                },
            };
            const data = await fetchApi(url, options);
            return OrderSchema.array().parse(data.results);
        },
    })
}

export function useGetMyOrders() {
    const { data: allOrders, isLoading: isLoadingAll } = useGetAllOrders();
    const { user: currentUser, isLoading: isLoadingAuth } = useAuth();

    return {
        data: useMemo(() => {
            if (!allOrders || !currentUser) {
                return [];
            }
            return allOrders.filter(order => !(order.state === STATE_CANCELED || order.state === STATE_DELIVERED) && order.employee?.username === currentUser.username);
        }, [allOrders, currentUser]),
        isLoading: isLoadingAll || isLoadingAuth
    }
}

export function useGetOtherOrders() {
    const {data: allOrders, isLoading: isLoadingAll} = useGetAllOrders();
    const {user: currentUser, isLoading: isLoadingAuth} = useAuth();

    return {
        data: useMemo(() => {
            if (!allOrders || !currentUser) {
                return [];
            }
            return allOrders.filter(order => order.state === STATE_PENDING && !(order.employee));
        }, [allOrders, currentUser]),
        isLoading: isLoadingAll || isLoadingAuth
    };
}

export function useGetLogOrders() {
    const {data: allOrders, isLoading: isLoadingAll} = useGetAllOrders();

    return {
        data: useMemo(() => {
            if (!allOrders) {
                return [];
            }
            return allOrders.filter(order => order.state === STATE_CANCELED || order.state === STATE_DELIVERED);
        }, [allOrders]),
        isLoading: isLoadingAll
    };
}

export function useGetCurrentUserOrders() {
    const { data: allOrders, isLoading: isLoadingAll } = useGetAllOrders()
    const { user: currentUser, isLoading: isLoadingAuth } = useAuth()

    return {
        data: useMemo(() => {
            if (!allOrders || !currentUser) {
                return []
            }
            // Filter orders where the current user is the customer
            return allOrders.filter((order) => order.user.username === currentUser.username)
        }, [allOrders, currentUser]),
        isLoading: isLoadingAll || isLoadingAuth,
    }
}

export function useGetCurrentUserActiveOrders() {
    const { data: allOrders, isLoading: isLoadingAll } = useGetAllOrders()
    const { user: currentUser, isLoading: isLoadingAuth } = useAuth()

    return {
        data: useMemo(() => {
            if (!allOrders || !currentUser) {
                return []
            }
            return allOrders.filter(
                (order) =>
                    order.user.username === currentUser.username &&
                    !(order.state === STATE_CANCELED || order.state === STATE_DELIVERED),
            )
        }, [allOrders, currentUser]),
        isLoading: isLoadingAll || isLoadingAuth,
    }
}

export function useGetCurrentUserHistoricalOrders() {
    const { data: allOrders, isLoading: isLoadingAll } = useGetAllOrders()
    const { user: currentUser, isLoading: isLoadingAuth } = useAuth()

    return {
        data: useMemo(() => {
            if (!allOrders || !currentUser) {
                return []
            }
            return allOrders.filter(
                (order) =>
                    order.user.username === currentUser.username &&
                    (order.state === STATE_CANCELED || order.state === STATE_DELIVERED),
            )
        }, [allOrders, currentUser]),
        isLoading: isLoadingAll || isLoadingAuth,
    }
}

// pendiente de revisión
export function useUpdateOrderState() {
    const getAccessToken = useAccessTokenGetter();
    const qc = useQueryClient();

    return useMutation({
        mutationFn: async (orderId: number) => {
            const payload = orderId;
            const url = `${BASE_API_URL}/orders`;
            const options = {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                    Authorization: `Bearer ${await getAccessToken()}`,
                },
                body: JSON.stringify(payload),
            };
            return fetchApi(url, options);
        }, onSuccess: () => qc.invalidateQueries({queryKey: ["orders"]}),
    });
}

export function useCancelOrder() {
    const getAccessToken = useAccessTokenGetter();
    const qc = useQueryClient();

    return useMutation({
        mutationFn: async (orderId: number) => {
            const url = `${BASE_API_URL}/orders/${orderId}`;
            const options = {
                method: "DELETE",
                headers: {
                    Authorization: `Bearer ${await getAccessToken()}`,
                },
            };
            return fetchApi(url, options);
        }, onSuccess: () => qc.invalidateQueries({queryKey: ["orders"]}),
    });
}