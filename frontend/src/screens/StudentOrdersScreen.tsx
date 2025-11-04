import { useMemo, useState } from "react"
import { CommonLayout } from "@/components/CommonLayout/CommonLayout"
import { InfoBody, InfoSection, InfoTitle } from "@/components/InfoSection/InfoSection"
import { useGetCurrentUserActiveOrders, useGetCurrentUserHistoricalOrders, useCancelOrder } from "@/services/OrderService"
import type {ColumnConfig, SortableOrderKey, SortDirection} from "@/components/ui/SortableTableHeader"
import { StudentOrdersTable } from "@/components/OrderInfo/StudentOrdersTable"
import { sortOrderData } from "@/components/OrderInfo/SortOrderData"
import { useFormToasts } from "@/hooks/use-form-toasts.ts";
import { useToast } from "@/hooks/use-toast.ts";


const columns: ColumnConfig[] = [
    {key: "id", label: "ID", sortable: true, className: "w-[100px]"},
    {key: "state", label: "Estado", sortable: true},
    {key: "id", label:"Productos", sortable:true},
    {key: "total", label: "Precio", sortable: true, className: "text-right"},
    {key: "acceptedAt", label: "Aceptado", sortable: true},
    {key: "completedAt", label: "Completado", sortable: true},
    {key: 'id', label: 'Acciones', sortable: false}
]


export const StudentOrdersScreen = () => {
    const { data: activeOrders, isLoading: isLoadingActive } = useGetCurrentUserActiveOrders()
    const { data: historicalOrders, isLoading: isLoadingHistorical } = useGetCurrentUserHistoricalOrders()
    const { showSuccessToast } = useFormToasts();
    const { toast } = useToast();

    const cancel = useCancelOrder();

    const [sortKey, setSortKey] = useState<SortableOrderKey>("id")
    const [sortDirection, setSortDirection] = useState<SortDirection>("desc")

    const handleSort = (key: SortableOrderKey) => {
        if (sortKey === key) {
            setSortDirection((prev) => (prev === "asc" ? "desc" : "asc"))
        } else {
            setSortKey(key)
            setSortDirection(key === "id" || key === "acceptedAt" ? "desc" : "asc")
        }
    }

    const handleCancel = (orderId: number, successTitle: string, errorTitle: string, errorDescription: string) => {
        cancel.mutate(orderId!, {
            onSuccess: () => showSuccessToast(successTitle),
            onError: () => toast({
                variant: "destructive",
                title: errorTitle,
                description: errorDescription
            }),
        });
    }

    const sortedActiveOrders = useMemo(
        () => sortOrderData(activeOrders, sortKey, sortDirection),
        [activeOrders, sortKey, sortDirection],
    )
    const sortedHistoricalOrders = useMemo(
        () => sortOrderData(historicalOrders, sortKey, sortDirection),
        [historicalOrders, sortKey, sortDirection],
    )

    return (
        <CommonLayout>
            <main className="min-h-screen bg-background">
                <InfoSection>
                    <InfoTitle>Seguimiento de Pedidos</InfoTitle>
                    <InfoBody>
                        Consulta el estado de tus pedidos en tiempo real. Puedes ver el progreso desde la confirmación hasta la
                        entrega. Los pedidos activos aparecen en la parte superior y el historial debajo.
                    </InfoBody>
                </InfoSection>

                <section className="container mx-auto px-4 pb-16">
                    <div className="space-y-8">
                        <StudentOrdersTable
                            title="Pedidos Activos"
                            description="Tus pedidos en proceso - pendientes de confirmación, aceptados o en preparación"
                            columns={columns}
                            orders={sortedActiveOrders}
                            onCancel={handleCancel}
                            showActions={true}
                            isLoading={isLoadingActive}
                            sortKey={sortKey}
                            sortDirection={sortDirection}
                            onSort={handleSort}
                        />

                        <StudentOrdersTable
                            title="Historial de Pedidos"
                            description="Pedidos completados o cancelados"
                            columns={columns}
                            orders={sortedHistoricalOrders}
                            onCancel={handleCancel}
                            showActions={false}
                            isLoading={isLoadingHistorical}
                            sortKey={sortKey}
                            sortDirection={sortDirection}
                            onSort={handleSort}
                        />
                    </div>
                </section>
            </main>
        </CommonLayout>
    )
}
