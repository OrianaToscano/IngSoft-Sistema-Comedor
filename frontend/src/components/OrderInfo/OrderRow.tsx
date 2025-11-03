import {Order} from "@/models/Order";
import {format} from 'date-fns';
import {getStatusStyles} from "@/lib/utils";
import {STATUS_PENDING, STATUS_COMPLETED, STATUS_PREPARING} from "@/config/order-status";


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
    const statusClasses = getStatusStyles(order.status);

    return (<tr className="hover:bg-muted/50">
        <td className="px-6 py-4 whitespace-nowrap text-sm font-medium">{order.id}</td>
        <td className="px-6 py-4 whitespace-nowrap text-sm">
            {order.user.name} {order.user.surname}
            <span className="block text-xs text-muted-foreground">{order.user.username}</span>
        </td>
        <td className="px-6 py-4 whitespace-nowrap text-sm">
                <span className={statusClasses}>
                    {order.status}
                </span>
        </td>
        <td className="px-6 py-4 whitespace-nowrap text-sm font-mono">${order.finalPrice.toFixed(2)}</td>
        <td className="px-6 py-4 whitespace-nowrap text-sm text-muted-foreground">
            {formatTimestamp(order.acceptedAt)}
        </td>
        <td className="px-6 py-4 whitespace-nowrap text-sm">
            {order.status === STATUS_PENDING &&
                <button onClick={() => onUpdate(order.id, "Pedido aceptado", "Error al aceptar el pedido")}
                        disabled={disabled}
                        className="bg-cyan-500/70 text-white px-3 py-1 rounded-md hover:bg-cyan-700 font-medium text-xs">
                    {disabled ? "..." : "Aceptar"}
                </button>}
            {order.status === STATUS_PREPARING &&
                <button onClick={() => onUpdate(order.id, "Pedido completado", "Error al completar el pedido")}
                        disabled={disabled}
                        className="bg-green-500/70 text-white px-3 py-1 rounded-md hover:bg-green-700 font-medium text-xs">
                    {disabled ? "..." : "Completar"}
                </button>}
            {order.status === STATUS_COMPLETED &&
                <button onClick={() => onUpdate(order.id, "Pedido entregado", "Error al entregar el pedido")}
                        disabled={disabled}
                        className="bg-teal-500/70 text-white px-3 py-1 rounded-md hover:bg-teal-700 font-medium text-xs">
                    {disabled ? "..." : "Entregar"}
                </button>}
        </td>
    </tr>);
}
