import {Order} from "@/models/Order";
import {format} from 'date-fns';
import {getStatusStyles} from "@/lib/utils";
import {STATE_PENDING, STATE_COMPLETED, STATE_PREPARING} from "@/config/order-state.ts";


type OrderRowProps = {
    order: Order;
    onUpdate: (orderId: number, successTitle: string, errorTitle: string) => void;
    disabled: boolean;
}


const formatTimestamp = (timestamp: string | null | undefined) => {
    if (!timestamp) return "N/A";
    try {
        return format(new Date(timestamp), "dd MMM HH:mm");
    } catch (error) {
        return `${error}`;
    }
}


export const OrderRow = ({order, onUpdate, disabled}: OrderRowProps) => {
    const stateClasses = getStatusStyles(order.state);

    return (<tr className="hover:bg-muted/50">
        <td className="px-6 py-4 whitespace-nowrap text-sm font-medium">{order.id}</td>
        <td className="px-6 py-4 whitespace-nowrap text-sm">
            {order.user.name} {order.user.surname}
            <span className="block text-xs text-muted-foreground">{order.user.username}</span>
        </td>
        <td className="px-6 py-4 whitespace-nowrap text-sm">
                <span className={stateClasses}>
                    {order.state}
                </span>
        </td>
        <td className="px-6 py-4 whitespace-nowrap text-sm font-mono">${order.total.toFixed(2)}</td>
        <td className="px-6 py-4 whitespace-nowrap text-sm text-muted-foreground">
            {formatTimestamp(order.acceptedAt)}
        </td>
        <td className="px-6 py-4 whitespace-nowrap text-sm">
            {order.state === STATE_PENDING &&
                <button onClick={() => onUpdate(order.id, "Pedido aceptado", "Error al aceptar el pedido")}
                        disabled={disabled}
                        className="bg-cyan-500/70 text-white px-3 py-1 rounded-md hover:bg-cyan-700 font-medium text-xs">
                    {disabled ? "..." : "Aceptar"}
                </button>}
            {order.state === STATE_PREPARING &&
                <button onClick={() => onUpdate(order.id, "Pedido completado", "Error al completar el pedido")}
                        disabled={disabled}
                        className="bg-green-500/70 text-white px-3 py-1 rounded-md hover:bg-green-700 font-medium text-xs">
                    {disabled ? "..." : "Completar"}
                </button>}
            {order.state === STATE_COMPLETED &&
                <button onClick={() => onUpdate(order.id, "Pedido entregado", "Error al entregar el pedido")}
                        disabled={disabled}
                        className="bg-teal-500/70 text-white px-3 py-1 rounded-md hover:bg-teal-700 font-medium text-xs">
                    {disabled ? "..." : "Entregar"}
                </button>}
        </td>
    </tr>);
}
