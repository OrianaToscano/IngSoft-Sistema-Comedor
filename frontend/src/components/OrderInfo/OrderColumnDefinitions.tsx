import { Order } from "@/models/Order";
import { getStateStyles, formatTimestamp } from "@/lib/utils";
import { ExpandableProducts } from "@/components/OrderInfo/ExpandableProduct";
import { OrderActions } from "@/components/OrderInfo/OrderActions";
import { ColumnConfig } from "@/components/ui/Table.tsx";

export type SortableOrderKey = keyof Order | 'cliente';
export type SortDirection = 'asc' | 'desc';

type ActionFunction = (order: Order) => void

const baseColumnConfigs: ColumnConfig<Order>[] = [
    { key: "id", label: "ID", sortable: true, className: "w-[100px]",
        render: (order) => <span className="font-medium">{order.id}</span>,},

    { key: "cliente", label: "Cliente", sortable: true,
        render: (order) => (
            <div>
                {order.user.name} {order.user.surname}
                <span className="block text-xs text-muted-foreground">{order.user.username}</span>
            </div>
        ),
    },
    { key: "state", label: "Estado", sortable: true,
        render: (order) => {
            const [stateText, stateClasses] = getStateStyles(order.state);
            return <span className={stateClasses}>{stateText}</span>;
        },
    },
    { key: "products", label: "Productos", sortable: false,
        render: (order) => <ExpandableProducts purchasables={order.purchasables} />,
    },
    { key: "total", label: "Precio", sortable: true, className: "text-right",
        render: (order) => <span className="font-mono">${order.total.toFixed(2)}</span>,
    },
];

const timestampColumnConfigs: ColumnConfig<Order>[] = [
    { key: "acceptedAt", label: "Aceptado", sortable: true,
        render: (order) => <span className="text-muted-foreground">{formatTimestamp(order.acceptedAt)}</span>,
    },
    { key: "completedAt", label: "Completado", sortable: true,
        render: (order) => <span className="text-muted-foreground">{formatTimestamp(order.completedAt)}</span>,
    },
];

const createActionsColumn =
    (onUpdate?:ActionFunction, onCancel?:ActionFunction, onRestore?:ActionFunction, disabled?: boolean): ColumnConfig<Order> => (
        { key: "actions", label: "Acciones", sortable: false,
            render: (order) => (
                <OrderActions
                    order={order}
                    onUpdate={onUpdate}
                    onCancel={onCancel}
                    onRestore={onRestore}
                    disabled={disabled}
                />
            ),
        });


export const getManagementColumns = (onUpdate:ActionFunction, disabled?: boolean): ColumnConfig<Order>[] => [
    ...baseColumnConfigs,
    ...timestampColumnConfigs,
    createActionsColumn(onUpdate, undefined, undefined, disabled),
];

export const getPendingOrdersColumns = (onUpdate:ActionFunction, disabled?: boolean): ColumnConfig<Order>[] => [
    ...baseColumnConfigs,
    createActionsColumn(onUpdate, undefined, undefined, disabled),
];

export const getHistoricalColumns = (): ColumnConfig<Order>[] => [
    ...baseColumnConfigs,
    ...timestampColumnConfigs,
];

export const getStudentActiveColumns = (onCancel:ActionFunction, onRestore:ActionFunction): ColumnConfig<Order>[] => [
    baseColumnConfigs[0],
    baseColumnConfigs[2],
    baseColumnConfigs[3],
    baseColumnConfigs[4],
    ...timestampColumnConfigs,
    createActionsColumn(undefined, onCancel, onRestore),
];

export const getStudentHistoricalColumns = (onRestore:ActionFunction): ColumnConfig<Order>[] => [
    baseColumnConfigs[0],
    baseColumnConfigs[2],
    baseColumnConfigs[3],
    baseColumnConfigs[4],
    ...timestampColumnConfigs,
    createActionsColumn(undefined, undefined, onRestore),
];