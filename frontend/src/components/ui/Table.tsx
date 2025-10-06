import React from "react"

interface TableProps extends React.HTMLAttributes<HTMLDivElement> {
    children: React.ReactNode
}

export const Table = React.forwardRef<HTMLDivElement, TableProps>(({children}, ref) => {
    return (
        <section ref={ref} className="container mx-auto px-4 pb-16">
            <div className="bg-card border border-border rounded-lg overflow-hidden">
                <div className="overflow-x-auto">
                    <table className="w-full">
                        {children}
                    </table>
                </div>
            </div>
        </section>
    )
})

Table.displayName = "Table"

interface TableHeaderProps {
    columns: string[];
    className?: string;
}

export const TableHeader = React.forwardRef<HTMLDivElement, TableHeaderProps>(({columns}) => {
    return (
        <thead className="bg-muted/50 border-b border-border">
        <tr>
            {columns.map((column, index) => (
                <th key={index} className="px-6 py-4 text-left text-sm font-semibold text-foreground">
                    {column}
                </th>
            ))}
        </tr>
        </thead>
    )
})


TableHeader.displayName = "TableHeader"

