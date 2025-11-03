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


const tableColumns: ColumnConfig[] = [
    {key: 'id', label: 'ID', sortable: true, className: 'w-[100px]'},
    {key: 'cliente', label: 'Cliente', sortable: true},
    {key: 'status', label: 'Estado', sortable: true},
    {key: 'finalPrice', label: 'Precio', sortable: true, className: 'text-right'},
    {key: 'acceptedAt', label: 'Aceptado', sortable: true},
    {key: 'id', label: 'Acciones', sortable: false}
];

// eslint-disable-next-line react-refresh/only-export-components
export const sortData = (data: Order[] | undefined, key: SortableOrderKey, direction: SortDirection): Order[] => {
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
                                onSort
                            }: OrderTableProps) => {
    let tableContent;
    if (isLoading) {
        tableContent = (<tr>
            <td colSpan={6}>
                <LoadingInfo text="Cargando pedidos..."/>
            </td>
        </tr>);
    } else if (!orders || orders.length === 0) {
        tableContent = (<tr>
            <td colSpan={6} className='px-6 py-4 text-sm font-mono text-muted-foreground text-center'>
                No se encontraron pedidos.
            </td>
        </tr>);
    } else {
        tableContent = orders.map((order) => (<OrderRow
            key={order.id}
            order={order}
            onUpdate={onUpdate}
            disabled={disabled}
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
                    columns={tableColumns}
                    sortKey={sortKey}
                    sortDirection={sortDirection}
                    onSort={onSort}
                />
                <tbody>{tableContent}</tbody>
            </Table>
        </CardContent>
    </Card>);
};
