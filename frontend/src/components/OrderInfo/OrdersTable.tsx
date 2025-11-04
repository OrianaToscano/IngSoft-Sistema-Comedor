import {Card, CardContent, CardHeader, CardTitle} from "@/components/ui/Card";
import {Table} from "@/components/ui/Table";
import {LoadingInfo} from "@/components/LoadingInfo/LoadingInfo";
import {OrderRow} from "@/components/OrderInfo/OrderRow";
import {Order} from "@/models/Order";
import {
    type ColumnConfig,
    type SortableOrderKey,
    SortableTableHeader,
    type SortDirection
} from "@/components/ui/SortableTableHeader";


type OrderTableProps = {
    title: string;
    description: string;
    orders: Order[] | undefined;
    isLoading: boolean;
    onUpdate: (orderId: number, successTitle: string, errorTitle: string) => void;
    disabled: boolean;
    sortKey: SortableOrderKey;
    sortDirection: SortDirection;
    onSort: (key: SortableOrderKey) => void;
    columns: ColumnConfig[];
    showTimestamps: boolean;
    showActions: boolean;
}


export const OrdersTable = ({
                                title,
                                description,
                                orders,
                                isLoading,
                                onUpdate,
                                disabled,
                                sortKey,
                                sortDirection,
                                onSort,
                                columns,
                                showTimestamps,
                                showActions
                            }: OrderTableProps) => {
    let tableContent;
    if (isLoading) {
        tableContent = (<tr>
            <td colSpan={columns.length} className='px-6 py-4 text-sm font-mono text-muted-foreground text-center'>
                <LoadingInfo text="Cargando pedidos..."/>
            </td>
        </tr>);
    } else if (!orders || orders.length === 0) {
        tableContent = (<tr>
            <td colSpan={columns.length} className='px-6 py-4 text-sm font-mono text-muted-foreground text-center'>
                No se encontraron pedidos.
            </td>
        </tr>);
    } else {
        tableContent = orders.map((order) => (<OrderRow
            key={order.id}
            order={order}
            onUpdate={onUpdate}
            disabled={disabled}
            showTimestamps={showTimestamps}
            showActions={showActions}
        />));
    }

    return (<Card>
        <CardHeader>
            <CardTitle>{title}</CardTitle>
            <p className="text-muted-foreground text-sm pt-1">{description}</p>
        </CardHeader>
        <CardContent>
            <Table>
                <SortableTableHeader
                    columns={columns}
                    sortKey={sortKey}
                    sortDirection={sortDirection}
                    onSort={onSort}
                />
                <tbody>{tableContent}</tbody>
            </Table>
        </CardContent>
    </Card>);
};
