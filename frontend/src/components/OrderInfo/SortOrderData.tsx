import {Order} from "@/models/Order";
import type {SortableOrderKey, SortDirection} from "@/components/ui/SortableTableHeader";


export const sortOrderData = (data: Order[] | undefined, key: SortableOrderKey, direction: SortDirection): Order[] => {
    if (!data) return [];

    return [...data].sort((a, b) => {
        let aVal;
        let bVal;

        if (key === 'cliente') {
            aVal = a.user.username.toLowerCase();
            bVal = b.user.username.toLowerCase();
        } else {
            aVal = a[key as keyof Order];
            bVal = b[key as keyof Order];
        }

        if (aVal === null || aVal === undefined) return 1;
        if (bVal === null || bVal === undefined) return -1;

        let comparison = 0;
        if (aVal > bVal) {
            comparison = 1;
        } else if (aVal < bVal) {
            comparison = -1;
        }

        return direction === 'desc' ? (comparison * -1) : comparison;
    });
};
