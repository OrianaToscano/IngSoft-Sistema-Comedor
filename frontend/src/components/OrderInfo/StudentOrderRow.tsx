import type { Order } from "@/models/Order"
import { format } from "date-fns"
import { getStateStyles } from "@/lib/utils"
import { ExpandableProducts } from "@/components/OrderInfo/ExpandableProduct.tsx"
import { STATE_PENDING } from "@/config/order-state.ts"
import { ShoppingCart } from "lucide-react"
import { useCart } from "@/contexts/CartContext.tsx"
import {usePurchasableMenu} from "@/services/PurchasableServices.ts";

type StudentOrderRowProps = {
    order: Order
    onCancel: (orderId: number, successTitle: string, errorTitle: string, errorDescription: string) => void;
    showActions: boolean;
}

const formatTimestamp = (timestamp: string | null | undefined) => {
    if (!timestamp) return "N/A"
    try {
        return format(new Date(timestamp), "dd MMM HH:mm")
    } catch (error) {
        return `${error}`
    }
}

export const StudentOrderRow = ({order, onCancel, showActions}: StudentOrderRowProps) => {
    const stateClasses = getStateStyles(order.state)
    const { data: allProducts } = usePurchasableMenu()
    const { restoreCart } = useCart()

    const handleRestore = () => {
        if(allProducts){
            restoreCart(order.purchasables, allProducts)
        }
    }

    return (
        <tr className="hover:bg-muted/50">
            <td className="px-6 py-4 whitespace-nowrap text-sm font-medium">{order.id}</td>
            <td className="px-6 py-4 whitespace-nowrap text-sm"><span className={stateClasses}>{order.state}</span></td>
            <ExpandableProducts purchasables={order.purchasables}/>
            <td className="px-6 py-4 whitespace-nowrap text-sm font-mono">${order.total.toFixed(2)}</td>
            <td className="px-6 py-4 whitespace-nowrap text-sm text-muted-foreground">{formatTimestamp(order.acceptedAt)}</td>
            <td className="px-6 py-4 whitespace-nowrap text-sm text-muted-foreground">{formatTimestamp(order.completedAt)}</td>
            <td className="px-6 py-4 whitespace-nowrap text-sm">
                <div className="flex items-center gap-2">
                    {showActions && (
                        <button
                            onClick={() =>
                                onCancel(order.id, "Pedido cancelado", "Error al cancelar el pedido", "El pedido ya está en preparación")
                            }
                            disabled={order.state !== STATE_PENDING}
                            className="bg-muted text-foreground px-3 py-1 rounded-md hover:bg-muted/70 text-xs font-medium disabled:opacity-50"
                        >
                            Cancelar
                        </button>
                    )}

                    <button
                        onClick={handleRestore}
                        className="p-2 rounded-md hover:bg-muted transition-colors"
                    >
                        <ShoppingCart className="w-4 h-4 text-foreground" />
                    </button>
                </div>
            </td>
        </tr>
    )
}
