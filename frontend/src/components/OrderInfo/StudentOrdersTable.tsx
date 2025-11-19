import { Order } from "@/models/Order";
import { Table } from "@/components/ui/Table.tsx";
import { getStudentActiveColumns, getStudentHistoricalColumns, SortableOrderKey, SortDirection
} from "@/components/OrderInfo/OrderColumnDefinitions";
import { useCart } from "@/contexts/CartContext";
import { usePurchasableMenu } from "@/services/PurchasableServices";
import {Card, CardContent, CardHeader, CardTitle} from "@/components/ui/Card.tsx";


interface StudentOrdersTableProps {
    title: string;
    description: string;
    orders: Order[] | undefined;
    onCancel: (orderId: number, successTitle: string, errorTitle: string, errorDescription: string) => void;
    showActions: boolean;
    isLoading: boolean;
    sortKey: SortableOrderKey;
    sortDirection: SortDirection;
    onSort: (key: SortableOrderKey) => void;
    variant: "active" | "historical";
}


export const StudentOrdersTable = (props: StudentOrdersTableProps) => {
    const { data: allProducts } = usePurchasableMenu();
    const { restoreCart } = useCart();

    const handleCancel = (order: Order) => {
        props.onCancel(order.id, "Pedido cancelado", "Error al cancelar el pedido", "El pedido ya está en preparación");
    };

    const handleRestore = (order: Order) => {
        if (allProducts) {
            restoreCart(order.purchasables, allProducts);
        }
    };

    const columns = props.variant == "active"
        ? getStudentActiveColumns(handleCancel, handleRestore)
        : getStudentHistoricalColumns(handleRestore)

    return (
        <Card>
            <CardHeader>
                <CardTitle>{props.title}</CardTitle>
                <p className="text-muted-foreground text-sm pt-1">{props.description}</p>
            </CardHeader>
            <CardContent>
                <Table
                    columns={columns}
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