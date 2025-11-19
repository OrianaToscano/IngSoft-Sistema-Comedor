import { LoadingInfo } from "@/components/LoadingInfo/LoadingInfo";
import { SortableTableHeader } from "@/components/ui/SortableTableHeader";
import { SortDirection } from "@/components/ui/SortData";
import React from "react";

export interface ColumnConfig<T> {
    key: string;
    label: string;
    sortable?: boolean;
    className?: string;
    render: (item: T, index: number) => React.ReactNode;
}

interface TableProps<T, K extends string = string> {
    columns: ColumnConfig<T>[];
    data: T[] | undefined;
    isLoading: boolean;
    emptyMessage?: string;
    loadingMessage?: string;
    sortConfig: {
        sortKey: K;
        sortDirection: SortDirection;
        onSort: (key: K) => void;
    };
}

export const Table = <T, K extends string = string>({
                                                        columns,
                                                        data,
                                                        isLoading,
                                                        emptyMessage = "No se encontraron elementos.",
                                                        loadingMessage = "Cargando...",
                                                        sortConfig,
                                                    }: TableProps<T, K>) => {
    let tableContent;
    if (isLoading) {
        tableContent = (
            <tr>
                <td colSpan={columns.length} className="px-6 py-4 text-sm font-mono text-muted-foreground text-center">
                    <LoadingInfo text={loadingMessage} />
                </td>
            </tr>
        );
    } else if (!data || data.length === 0) {
        tableContent = (
            <tr>
                <td colSpan={columns.length} className="px-6 py-4 text-sm font-mono text-muted-foreground text-center">
                    {emptyMessage}
                </td>
            </tr>
        );
    } else {
        tableContent = data.map((item, index) => (
            <tr key={index} className="bg-card hover:bg-muted/50 border-b-0">
                {columns.map((column) => (
                    <td key={column.key} className="px-6 py-4 whitespace-nowrap text-sm">
                        {column.render(item, index)}
                    </td>
                ))}
            </tr>
        ));
    }

    const headerColumns = columns.map(col => ({
        key: col.key,
        label: col.label,
        sortable: col.sortable ?? false,
        className: col.className
    }));

    return (
        <section className="container mx-auto px-4 pb-16">
            <div className="bg-card border border-border rounded-lg overflow-hidden">
                <div className="overflow-x-auto">
                    <table className="w-full">
                        <SortableTableHeader
                            columns={headerColumns}
                            sortKey={sortConfig.sortKey}
                            sortDirection={sortConfig.sortDirection}
                            onSort={sortConfig.onSort}
                        />
                        <tbody>{tableContent}</tbody>
                    </table>
                </div>
            </div>
        </section>
    );
};