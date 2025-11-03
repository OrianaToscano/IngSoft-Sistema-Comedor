import {Card, CardContent, CardHeader, CardTitle} from "@/components/ui/Card"
import {Table} from "@/components/ui/Table"
import {LoadingInfo} from "@/components/LoadingInfo/LoadingInfo"
import {StudentOrderRow} from "@/components/OrderInfo/StudentOrderRow"
import type {Order} from "@/models/Order"
import {
    type ColumnConfig,
    type SortableOrderKey,
    SortableTableHeader,
    type SortDirection,
} from "@/components/ui/SortableTableHeader"

const tableColumns: ColumnConfig[] = [
    {key: "id", label: "ID", sortable: true, className: "w-[100px]"},
    {key: "state", label: "Estado", sortable: true},
    {key: "total", label: "Precio", sortable: true, className: "text-right"},
    {key: "acceptedAt", label: "Aceptado", sortable: true},
    {key: "id", label: "Completado", sortable: false},
]

export const sortStudentOrderData = (
    data: Order[] | undefined,
    key: SortableOrderKey,
    direction: SortDirection,
): Order[] => {
    if (!data) return []

    return [...data].sort((a, b) => {
        let aVal
        let bVal

        aVal = a[key as keyof Order]
        bVal = b[key as keyof Order]

        if (aVal === null || aVal === undefined) return 1
        if (bVal === null || bVal === undefined) return -1

        let comparison = 0
        if (aVal > bVal) {
            comparison = 1
        } else if (aVal < bVal) {
            comparison = -1
        }

        return direction === "desc" ? comparison * -1 : comparison
    })
}

type StudentOrdersTableProps = {
    title: string
    description: string
    orders: Order[] | undefined
    isLoading: boolean
    sortKey: SortableOrderKey
    sortDirection: SortDirection
    onSort: (key: SortableOrderKey) => void
}

export const StudentOrdersTable = ({
                                       title,
                                       description,
                                       orders,
                                       isLoading,
                                       sortKey,
                                       sortDirection,
                                       onSort,
                                   }: StudentOrdersTableProps) => {
    let tableContent
    if (isLoading) {
        tableContent = (
            <tr>
                <td colSpan={5}>
                    <LoadingInfo text="Cargando pedidos..."/>
                </td>
            </tr>
        )
    } else if (!orders || orders.length === 0) {
        tableContent = (
            <tr>
                <td colSpan={5} className="px-6 py-4 text-sm font-mono text-muted-foreground text-center">
                    No se encontraron pedidos.
                </td>
            </tr>
        )
    } else {
        tableContent = orders.map((order) => <StudentOrderRow key={order.id} order={order}/>)
    }

    return (
        <Card>
            <CardHeader>
                <CardTitle>{title}</CardTitle>
                <p className="text-muted-foreground text-sm pt-1">{description}</p>
            </CardHeader>
            <CardContent>
                <Table>
                    <SortableTableHeader columns={tableColumns} sortKey={sortKey} sortDirection={sortDirection}
                                         onSort={onSort}/>
                    <tbody>{tableContent}</tbody>
                </Table>
            </CardContent>
        </Card>
    )
}
