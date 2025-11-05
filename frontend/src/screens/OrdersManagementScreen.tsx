import {useMemo, useState} from "react";
import {CommonLayout} from "@/components/CommonLayout/CommonLayout";
import {InfoBody, InfoSection, InfoTitle} from "@/components/InfoSection/InfoSection";
import {useGetLogOrders, useGetMyOrders, useGetOtherOrders, useUpdateOrderState} from "@/services/OrderService";
import {useFormToasts} from "@/hooks/use-form-toasts";
import {type ColumnConfig, type SortableOrderKey, type SortDirection} from "@/components/ui/SortableTableHeader";
import {OrdersTable} from "@/components/OrderInfo/OrdersTable";
import {sortOrderData} from "@/components/OrderInfo/SortOrderData.tsx";


const baseColumns: ColumnConfig[] = [
    {key: 'id', label: 'ID', sortable: true},
    {key: 'cliente', label: 'Cliente', sortable: true},
    {key: 'id', label: 'Productos', sortable:true},
    {key: 'state', label: 'Estado', sortable: true},
    {key: 'total', label: 'Precio', sortable: true},
];


const myOrdersCols: ColumnConfig[] = [
    ...baseColumns,
    {key: 'acceptedAt', label: 'Aceptado', sortable: true},
    {key: 'completedAt', label: 'Completado', sortable: true},
    {key: 'id', label: 'Acciones', sortable: false}
];


const pendingCols: ColumnConfig[] = [
    ...baseColumns,
    {key: 'id', label: 'Acciones', sortable: false}
];


const historicCols: ColumnConfig[] = [
    ...baseColumns,
    {key: 'acceptedAt', label: 'Aceptado', sortable: true},
    {key: 'completedAt', label: 'Completado', sortable: true},
];



export const OrdersManagementScreen = () => {
    const {data: myOrders, isLoading: isLoadingMy} = useGetMyOrders();
    const {data: otherOrders, isLoading: isLoadingOther} = useGetOtherOrders();
    const {data: logOrders, isLoading: isLoadingLog} = useGetLogOrders();

    const {showApiError, showSuccessToast} = useFormToasts();

    const update = useUpdateOrderState();

    const [sortKey, setSortKey] = useState<SortableOrderKey>('id');
    const [sortDirection, setSortDirection] = useState<SortDirection>('asc');

    const handleSort = (key: SortableOrderKey) => {
        if (sortKey === key) {
            setSortDirection(prev => prev === 'asc' ? 'desc' : 'asc');
        } else {
            setSortKey(key);
            setSortDirection(key === 'id' || key === 'acceptedAt' ? 'desc' : 'asc');
        }
    };

    const sortedMyOrders = useMemo(() => sortOrderData(myOrders, sortKey, sortDirection), [myOrders, sortKey, sortDirection]);
    const sortedOtherOrders = useMemo(() => sortOrderData(otherOrders, sortKey, sortDirection), [otherOrders, sortKey, sortDirection]);
    const sortedLogOrders = useMemo(() => sortOrderData(logOrders, sortKey, sortDirection), [logOrders, sortKey, sortDirection]);

    const handleUpdate = (orderId: number, successTitle: string, errorTitle: string) => {
        update.mutate(orderId, {
            onSuccess: () => {
                showSuccessToast(successTitle);
            }, onError: (error: Error) => {
                showApiError(error, errorTitle);
            }
        });
    }

    return (<CommonLayout>
        <main className="min-h-screen bg-background">
            <InfoSection>
                <InfoTitle>Gestión de pedidos</InfoTitle>
                <InfoBody>
                    Administra el flujo de pedidos en tiempo real. Acepta nuevos pedidos, actualiza su estado (en
                    preparación, listo para retirar, entregado) y consulta el historial de pedidos cancelados y
                    entregados.
                </InfoBody>
            </InfoSection>

            <section className="container mx-auto px-4 pb-16">
                <div className="space-y-8">
                    <OrdersTable
                        title="Mis pedidos"
                        description="Pedidos que has aceptado y están en preparación"
                        orders={sortedMyOrders}
                        isLoading={isLoadingMy}
                        onUpdate={handleUpdate}
                        disabled={update.isPending}
                        sortKey={sortKey}
                        sortDirection={sortDirection}
                        onSort={handleSort}
                        columns={myOrdersCols}
                        showTimestamps={true}
                        showActions={true}
                    />

                    <OrdersTable
                        title="Pedidos disponibles"
                        description="Pedidos pendientes de aceptación"
                        orders={sortedOtherOrders}
                        isLoading={isLoadingOther}
                        onUpdate={handleUpdate}
                        disabled={update.isPending}
                        sortKey={sortKey}
                        sortDirection={sortDirection}
                        onSort={handleSort}
                        columns={pendingCols}
                        showTimestamps={false}
                        showActions={true}
                    />

                    <OrdersTable
                        title="Histórico de pedidos"
                        description="Pedidos que fueron entregados o cancelados"
                        orders={sortedLogOrders}
                        isLoading={isLoadingLog}
                        onUpdate={handleUpdate}
                        disabled={update.isPending}
                        sortKey={sortKey}
                        sortDirection={sortDirection}
                        onSort={handleSort}
                        columns={historicCols}
                        showTimestamps={true}
                        showActions={false}
                    />
                </div>
            </section>
        </main>
    </CommonLayout>);
};
