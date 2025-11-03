import {type ClassValue, clsx} from 'clsx'
import {twMerge} from 'tailwind-merge'
import {OrderStatus} from "@/models/Order";
import {
    STATUS_PENDING,
    STATUS_PREPARING,
    STATUS_COMPLETED,
    STATUS_DELIVERED,
    STATUS_CANCELED
} from "@/config/order-status";


export function cn(...inputs: ClassValue[]) {
    return twMerge(clsx(inputs))
}


export const getStatusStyles = (status: OrderStatus): string => {
    const baseClasses = "px-2 py-1 rounded-full text-xs font-medium";

    switch (status) {
        case STATUS_PENDING:
            return `${baseClasses} bg-yellow-500/20 text-yellow-300`;
        case STATUS_PREPARING:
            return `${baseClasses} bg-cyan-500/20 text-blue-300`;
        case STATUS_COMPLETED:
            return `${baseClasses} bg-green-500/20 text-green-300`;
        case STATUS_DELIVERED:
            return `${baseClasses} bg-teal-500/20 text-teal-300`;
        case STATUS_CANCELED:
            return `${baseClasses} bg-red-500/20 text-red-300`;
        default:
            return `${baseClasses} bg-gray-500/20 text-gray-300`;
    }
};
