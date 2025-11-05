import {Card, CardContent, CardHeader, CardTitle} from "@/components/ui/Card"
import {Table} from "@/components/ui/Table"
import {LoadingInfo} from "@/components/LoadingInfo/LoadingInfo"
import {StudentOrderRow} from "@/components/OrderInfo/StudentOrderRow"
import type {Order} from "@/models/Order"
import { type ColumnConfig, type SortableOrderKey, SortableTableHeader, type SortDirection } from "@/components/ui/SortableTableHeader"


type StudentOrdersTableProps = {
    title: string
    description: string
    columns: ColumnConfig[]
    orders: Order[] | undefined
    onCancel: (orderId: number, successTitle: string, errorTitle: string, errorDescription: string) => void
    showActions: boolean
    isLoading: boolean
    sortKey: SortableOrderKey
    sortDirection: SortDirection
    onSort: (key: SortableOrderKey) => void
}

export const StudentOrdersTable = ({
                                       title,
                                       description,
                                       columns,
                                       orders,
                                       onCancel,
                                       showActions,
                                       isLoading,
                                       sortKey,
                                       sortDirection,
                                       onSort,
                                   }: StudentOrdersTableProps) => {
    let tableContent
    if (isLoading) {
        tableContent = (
            <tr>
                <td colSpan={columns.length} className='px-6 py-4 text-sm font-mono text-muted-foreground text-center'>
                    <LoadingInfo text="Cargando pedidos..."/>
                </td>
            </tr>
        )
    } else if (!orders || orders.length === 0) {
        tableContent = (
            <tr>
                <td colSpan={columns.length} className="px-6 py-4 text-sm font-mono text-muted-foreground text-center">
                    No se encontraron pedidos.
                </td>
            </tr>
        )
    } else {
        tableContent = orders.map((order) =>
            <StudentOrderRow key={order.id}
                             order={order}
                             onCancel={onCancel}
                             showActions={showActions}
                             />)
    }

    return (
        <Card>
            <CardHeader>
                <CardTitle>{title}</CardTitle>
                <p className="text-muted-foreground text-sm pt-1">{description}</p>
            </CardHeader>
            <CardContent>
                <Table>
                    <SortableTableHeader columns={columns} sortKey={sortKey} sortDirection={sortDirection}
                                         onSort={onSort}/>
                    <tbody>{tableContent}</tbody>
                </Table>
            </CardContent>
        </Card>
    )
}
