import { Ingredient } from "@/models/Ingredient";
import { Badge } from "@/components/ui/Badge";
import { ColumnConfig } from "@/components/ui/Table.tsx";

export type SortableIngredientKey = 'id' | 'name' | 'stock' | 'minimumStock' | 'unit' | 'status';

const getStockStatus = (ingredient: Ingredient) => {
    const percentage = (ingredient.stock / ingredient.minimumStock) * 100;
    if (percentage <= 50) return "critical";
    if (percentage <= 100) return "low";
    return "good";
};

const getStockBadge = (ingredient: Ingredient) => {
    const status = getStockStatus(ingredient);
    if (status === "critical") return <Badge variant="destructive">Stock Crítico</Badge>;
    if (status === "low") return <Badge variant="warning">Stock Bajo</Badge>;
    return <Badge variant="success">Stock OK</Badge>;
};

export const getIngredientColumns = (): ColumnConfig<Ingredient>[] => [
    { key: "id", label: "ID", sortable: true, className: "w-[100px]",
        render: (ingredient) => <span className="font-mono text-muted-foreground">{ingredient.id}</span>,
    },
    { key: "name", label: "Nombre", sortable: true,
        render: (ingredient) => <span className="font-medium text-foreground">{ingredient.name}</span>,
    },
    { key: "stock", label: "Stock Actual", sortable: true,
        render: (ingredient) => <span className="font-semibold text-primary">{ingredient.stock}</span>,
    },
    { key: "minimumStock", label: "Stock Minimo", sortable: true,
        render: (ingredient) => <span className="text-foreground/80">{ingredient.minimumStock}</span>,
    },
    { key: "unit", label: "Unidad", sortable: true,
        render: (ingredient) => <span className="text-muted-foreground">{ingredient.unit}</span>,
    },
    { key: "status", label: "Estado", sortable: true,
        render: (ingredient) => getStockBadge(ingredient),
    },
];