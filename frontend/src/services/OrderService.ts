import {useMutation, useQueryClient} from "@tanstack/react-query";
import {BASE_API_URL} from "@/config/app-query-client";
import { OrderCreate, OrderCreateSchema } from "@/models/Order";
import {useAccessTokenGetter} from "@/services/TokenContext";
import {fetchApi} from "@/lib/api";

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