import type {Order} from "@/models/Order"
import {format} from "date-fns"
import {getStatusStyles} from "@/lib/utils"

type StudentOrderRowProps = {
    order: Order
}

const formatTimestamp = (timestamp: string | null | undefined) => {
    if (!timestamp) return "N/A"
    try {
        return format(new Date(timestamp), "dd MMM HH:mm")
    } catch (error) {
        return `${error}`
    }
}

export const StudentOrderRow = ({order}: StudentOrderRowProps) => {
    const stateClasses = getStatusStyles(order.state)

    return (
        <tr className="hover:bg-muted/50">
            <td className="px-6 py-4 whitespace-nowrap text-sm font-medium">{order.id}</td>
            <td className="px-6 py-4 whitespace-nowrap text-sm">
                <span className={stateClasses}>{order.state}</span>
            </td>
            <td className="px-6 py-4 whitespace-nowrap text-sm font-mono">${order.total.toFixed(2)}</td>
            <td className="px-6 py-4 whitespace-nowrap text-sm text-muted-foreground">{formatTimestamp(order.acceptedAt)}</td>
            <td className="px-6 py-4 whitespace-nowrap text-sm text-muted-foreground">
                {formatTimestamp(order.completedAt)}
            </td>
        </tr>
    )
}
