import {Order} from "@/models/Order";
import {ArrowDown, ArrowUp, ChevronsUpDown} from "lucide-react";


export type SortableOrderKey = keyof Order | 'cliente';


export type SortDirection = 'asc' | 'desc';


export type ColumnConfig = {
    key: SortableOrderKey;
    label: string;
    sortable: boolean;
    className?: string;
};


type SortableTableHeaderProps = {
    columns: ColumnConfig[];
    sortKey: SortableOrderKey;
    sortDirection: SortDirection;
    onSort: (key: SortableOrderKey) => void;
};


const SortIcon = ({active, direction}: { active: boolean, direction: SortDirection }) => {
    if (!active) {
        return <ChevronsUpDown className="ml-2 h-4 w-4 opacity-30"/>;
    }
    return direction === 'asc' ? <ArrowUp className="ml-2 h-4 w-4"/> : <ArrowDown className="ml-2 h-4 w-4"/>;
};


export const SortableTableHeader = ({columns, sortKey, sortDirection, onSort}: SortableTableHeaderProps) => {
    return (<thead className="bg-muted/50 border-b border-border">
    <tr>
        {columns.map((col) => {
            if (col.sortable) {
                return (<th
                    key={col.key}
                    className={`px-6 py-4 text-left text-sm font-semibold text-foreground cursor-pointer hover:bg-muted ${col.className ?? ''}`}
                    onClick={() => onSort(col.key)}
                >
                    <div className="flex items-center">
                        {col.label}
                        <SortIcon
                            active={sortKey === col.key}
                            direction={sortDirection}
                        />
                    </div>
                </th>);
            }

            return (<th key={col.key}
                        className={`px-6 py-4 text-left text-sm font-semibold text-foreground ${col.className ?? ''}`}>
                {col.label}
            </th>);
        })}
    </tr>
    </thead>);
};
