import { type ClassValue, clsx } from 'clsx';
import { twMerge } from 'tailwind-merge';
import { OrderState } from "@/models/Order";
import { STATE_CANCELED, STATE_COMPLETED, STATE_DELIVERED, STATE_PENDING, STATE_PREPARING } from "@/config/constants/order-state.ts";
import { format } from "date-fns";


export function cn(...inputs: ClassValue[]) {
    return twMerge(clsx(inputs));
}


export const getStateStyles = (state: OrderState): [string, string] => {
    const baseClasses = "px-2 py-1 rounded-full text-xs font-medium";

    switch (state) {
        case STATE_PENDING:
            return ["PENDIENTE", `${baseClasses} bg-yellow-500/20 text-yellow-300`];
        case STATE_PREPARING:
            return ["EN PREPARACIÓN", `${baseClasses} bg-cyan-500/20 text-blue-300`];
        case STATE_COMPLETED:
            return ["COMPLETADO", `${baseClasses} bg-green-500/20 text-green-300`];
        case STATE_DELIVERED:
            return ["ENTREGADO", `${baseClasses} bg-teal-500/20 text-teal-300`];
        case STATE_CANCELED:
            return ["CANCELADO", `${baseClasses} bg-red-500/20 text-red-300`];
        default:
            return ["???", `${baseClasses} bg-gray-500/20 text-gray-300`];
    }
};


export function formatTimestamp(timestamp: string | null | undefined) {
    if (!timestamp) return "N/A";
    try {
        return format(new Date(`${timestamp}Z`), "dd MMM HH:mm");
    } catch {
        return "Fecha inválida";
    }
}
