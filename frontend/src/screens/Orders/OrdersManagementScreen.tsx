import {useMemo, useState} from "react";
import {useGetLogOrders, useGetMyOrders, useGetOtherOrders, useUpdateOrderState} from "@/services/OrderService.ts";
import {useFormToasts} from "@/hooks/use-form-toasts.ts";
import {InfoBody, InfoSection, InfoTitle} from "@/components/InfoSection/InfoSection.tsx";
import {CommonLayout} from "@/components/CommonLayout/CommonLayout.tsx";
import { SortableOrderKey, SortDirection } from "@/components/OrderInfo/OrderColumnDefinitions";
import {OrdersTable} from "@/components/OrderInfo/OrdersTable.tsx";
import {sortData} from "@/components/ui/SortData.tsx";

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
            setSortDirection((prev: string) => prev === 'asc' ? 'desc' : 'asc');
        } else {
            setSortKey(key);
            setSortDirection(key === 'id' || key === 'acceptedAt' ? 'desc' : 'asc');
        }
    };

    const sortedMyOrders = useMemo(() => sortData(myOrders, sortKey, sortDirection), [myOrders, sortKey, sortDirection]);
    const sortedOtherOrders = useMemo(() => sortData(otherOrders, sortKey, sortDirection), [otherOrders, sortKey, sortDirection]);
    const sortedLogOrders = useMemo(() => sortData(logOrders, sortKey, sortDirection), [logOrders, sortKey, sortDirection]);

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
                        showTimestamps={true}
                        showActions={true}
                        variant="management"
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
                        showTimestamps={false}
                        showActions={true}
                        variant="pending"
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
                        showTimestamps={true}
                        showActions={false}
                        variant="historical"
                    />
                </div>
            </section>
        </main>
    </CommonLayout>);
};