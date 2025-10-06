import {useQuery} from "@tanstack/react-query";
import {BASE_API_URL} from "@/config/app-query-client";
import {Purchasable, PurchasableSchema} from "@/models/Purchasable.ts";

export function usePurchasableMenu() {
    return useQuery({
        queryKey: ["purchasables"],
        queryFn: async (): Promise<Purchasable[]> => {
            const response = await fetch(BASE_API_URL + "/purchasables", {
                method: "GET",
                headers: {
                    Accept: "application/json",
                },
            });

            if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}`);
            }

            return PurchasableSchema.array().parse(await response.json());
        },
    });
}

export const useCategories = () => {
    const purchasablesData = usePurchasableMenu();
    const categories = purchasablesData.data?.map(item => item.category);
    return [...new Set(categories)];
}