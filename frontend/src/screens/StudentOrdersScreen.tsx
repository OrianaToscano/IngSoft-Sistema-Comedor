"use client"

import { useMemo, useState } from "react"
import { CommonLayout } from "@/components/CommonLayout/CommonLayout"
import { InfoBody, InfoSection, InfoTitle } from "@/components/InfoSection/InfoSection"
import { useGetCurrentUserActiveOrders, useGetCurrentUserHistoricalOrders } from "@/services/OrderService"
import type { SortableOrderKey, SortDirection } from "@/components/ui/SortableTableHeader"
import { StudentOrdersTable } from "@/components/OrderInfo/StudentOrdersTable"
import { sortOrderData } from "@/components/OrderInfo/SortOrderData"

export const StudentOrdersScreen = () => {
    const { data: activeOrders, isLoading: isLoadingActive } = useGetCurrentUserActiveOrders()
    const { data: historicalOrders, isLoading: isLoadingHistorical } = useGetCurrentUserHistoricalOrders()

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
                            orders={sortedActiveOrders}
                            isLoading={isLoadingActive}
                            sortKey={sortKey}
                            sortDirection={sortDirection}
                            onSort={handleSort}
                        />

                        <StudentOrdersTable
                            title="Historial de Pedidos"
                            description="Pedidos completados o cancelados"
                            orders={sortedHistoricalOrders}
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
