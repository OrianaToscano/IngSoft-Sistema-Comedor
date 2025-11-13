import { Order } from "@/models/Order";
import { Table } from "@/components/ui/Table.tsx";
import { SortableOrderKey, SortDirection } from "@/components/OrderInfo/OrderColumnDefinitions";
import { getManagementColumns, getPendingOrdersColumns, getHistoricalColumns, } from "@/components/OrderInfo/OrderColumnDefinitions";
import { STATE_PENDING, STATE_PREPARING, STATE_COMPLETED } from "@/config/constants/order-state.ts";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/Card";

interface BaseOrdersTableProps {
    title: string;
    description: string;
    orders: Order[] | undefined;
    isLoading: boolean;
    sortKey: SortableOrderKey;
    sortDirection: SortDirection;
    onSort: (key: SortableOrderKey) => void;
}

interface ManagementOrdersTableProps extends BaseOrdersTableProps {
    variant: "management" | "pending" | "historical";
    onUpdate: (orderId: number, successTitle: string, errorTitle: string) => void;
    disabled: boolean;
    showTimestamps: boolean;
    showActions: boolean;
}


const successTitles: Record<string, string> = {
    [STATE_PENDING]: "Pedido aceptado",
    [STATE_PREPARING]: "Pedido completado",
    [STATE_COMPLETED]: "Pedido entregado"
};

const errorTitles: Record<string, string> = {
    [STATE_PENDING]: "Error al aceptar el pedido",
    [STATE_PREPARING]: "Error al completar el pedido",
    [STATE_COMPLETED]: "Error al entregar el pedido"
};

export const OrdersTable = (props:ManagementOrdersTableProps) => {
    
    const handleUpdate = (order: Order) => {
        const successTitle = successTitles[order.state] || "Pedido actualizado";
        const errorTitle = errorTitles[order.state] || "Error al actualizar el pedido";
        props.onUpdate(order.id, successTitle, errorTitle);
    };

    const getColumns = () => {
        switch (props.variant) {
            case "pending":
                return getPendingOrdersColumns(handleUpdate, props.disabled);
            case "historical":
                return getHistoricalColumns();
            default:
                return getManagementColumns(handleUpdate, props.disabled);
        }
    };
    

    return (
        <Card>
            <CardHeader>
                <CardTitle>{props.title}</CardTitle>
                <p className="text-muted-foreground text-sm pt-1">{props.description}</p>
            </CardHeader>
            <CardContent>
                <Table
                    columns={getColumns()}
                    data={props.orders}
                    isLoading={props.isLoading}
                    sortConfig={{
                        sortKey: props.sortKey,
                        sortDirection: props.sortDirection,
                        onSort: props.onSort,
                    }}
                />
            </CardContent>
        </Card>
    );
};