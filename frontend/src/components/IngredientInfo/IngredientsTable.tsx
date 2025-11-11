import { Ingredient } from "@/models/Ingredient";
import { Table } from "@/components/ui/Table.tsx";
import { SortDirection } from "@/components/ui/SortData";
import { getIngredientColumns } from "./IngredientColumnDefinitions";
import { SortableIngredientKey } from "./IngredientColumnDefinitions";

interface IngredientsTableProps {
    ingredients: Ingredient[] | undefined;
    isLoading: boolean;
    sortConfig: {
        sortKey: SortableIngredientKey;
        sortDirection: SortDirection;
        onSort: (key: SortableIngredientKey) => void;
    };
}

export const IngredientsTable = ({ ingredients, isLoading, sortConfig }: IngredientsTableProps) => {
    const columns = getIngredientColumns();

    return (
        <Table
            columns={columns}
            data={ingredients}
            isLoading={isLoading}
            emptyMessage="No se encontraron ingredientes."
            loadingMessage="Cargando ingredientes..."
            sortConfig={sortConfig}
        />
    );
};