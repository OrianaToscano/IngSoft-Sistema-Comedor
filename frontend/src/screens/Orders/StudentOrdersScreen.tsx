import { useMemo, useState } from "react"
import { CommonLayout } from "@/components/CommonLayout/CommonLayout.tsx"
import { InfoBody, InfoSection, InfoTitle } from "@/components/InfoSection/InfoSection.tsx"
import { useGetCurrentUserActiveOrders, useGetCurrentUserHistoricalOrders, useCancelOrder } from "@/services/OrderService.ts"
import { SortableOrderKey, SortDirection } from "@/components/OrderInfo/OrderColumnDefinitions.tsx";
import { StudentOrdersTable } from "@/components/OrderInfo/StudentOrdersTable.tsx"
import { sortData } from "@/components/ui/SortData.tsx"
import { useFormToasts } from "@/hooks/use-form-toasts.ts";
import { useToast, BackendError } from "@/hooks/use-toast.ts";
import {getErrorMessage} from "@/config/constants/error-map.ts";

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
            setSortDirection((prev: string) => (prev === "asc" ? "desc" : "asc"))
        } else {
            setSortKey(key)
            setSortDirection(key === "id" || key === "acceptedAt" ? "desc" : "asc")
        }
    }

    const handleCancel = (orderId: number, successTitle: string, errorTitle: string) => {
        cancel.mutate(orderId!, {
            onSuccess: () => showSuccessToast(successTitle),
            onError: (error: BackendError) => {
                const backendMessage = error?.response?.data?.message || error?.message
                toast({
                    variant: "destructive",
                    title: errorTitle,
                    description: getErrorMessage(backendMessage)
                })
            },
        })
    }

    const sortedActiveOrders = useMemo(
        () => sortData(activeOrders, sortKey, sortDirection),
        [activeOrders, sortKey, sortDirection],
    )
    const sortedHistoricalOrders = useMemo(
        () => sortData(historicalOrders, sortKey, sortDirection),
        [historicalOrders, sortKey, sortDirection],
    )

    return (
        <CommonLayout>
                <InfoSection>
                    <InfoTitle>Seguimiento de Pedidos</InfoTitle>
                    <InfoBody>
                        Consulta el estado de tus pedidos en tiempo real. Puedes ver el progreso desde la confirmación hasta la
                        entrega. Los pedidos activos aparecen en la parte superior y el historial debajo.
                    </InfoBody>
                </InfoSection>

                <section className="container mx-auto px-4 pb-16">
                    <div className="space-y-8 bg-clip-content bg-background">
                        <StudentOrdersTable
                            title="Pedidos Activos"
                            description="Tus pedidos en proceso - pendientes de confirmación, aceptados o en preparación"
                            variant={"active"}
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
                            variant={"historical"}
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
        </CommonLayout>
    )
}
