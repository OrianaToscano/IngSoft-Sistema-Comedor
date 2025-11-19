import { useState, useMemo } from "react";
import { CommonLayout } from "@/components/CommonLayout/CommonLayout";
import { InfoBody, InfoSection, InfoTitle } from "@/components/InfoSection/InfoSection";
import { IngredientAmount } from "@/components/IngredientInfo/IngredientOverview.tsx";
import { IngredientsTable } from "@/components/IngredientInfo/IngredientsTable";
import { useIngredientStock } from "@/services/IngredientsServices";
import { sortData, SortDirection } from "@/components/ui/SortData";
import { SortableIngredientKey } from "@/components/IngredientInfo/IngredientColumnDefinitions";
import { Ingredient } from "@/models/Ingredient.ts";

export const IngredientStockScreen = () => {
    const { data: ingredients, isLoading } = useIngredientStock();
    const [searchTerm, setSearchTerm] = useState("");
    const [sortKey, setSortKey] = useState<SortableIngredientKey>('id');
    const [sortDirection, setSortDirection] = useState<SortDirection>('asc');

    const handleSort = (key: SortableIngredientKey) => {
        if (sortKey === key) {
            setSortDirection((prev: string) => prev === 'asc' ? 'desc' : 'asc');
        } else {
            setSortKey(key);
            setSortDirection('asc');
        }
    };

    const filteredAndSortedIngredients = useMemo(() => {
        const filtered = ingredients?.filter(
            (ingredient: Ingredient) =>
                ingredient.name.toLowerCase().includes(searchTerm.toLowerCase()) ||
                searchTerm.includes(ingredient.id.toString())
        );

        return sortData(filtered, sortKey, sortDirection, (ingredient: Ingredient, key) => {
            if (key === 'status') {
                const percentage = (ingredient.stock / ingredient.minimumStock) * 100;
                if (percentage <= 50) return 0; // critical
                if (percentage <= 100) return 1; // low
                return 2; // good
            }
            return ingredient[key as keyof Ingredient];
        });
    }, [ingredients, searchTerm, sortKey, sortDirection]);

    return (
        <CommonLayout>
            <InfoSection>
                <InfoTitle>Control de Stock de Ingredientes</InfoTitle>
                <InfoBody>
                    Monitoreo en tiempo real del inventario de ingredientes. Mantén el control de los productos
                    disponibles y recibe alertas cuando el stock esté bajo.
                </InfoBody>
            </InfoSection>

            <IngredientAmount ingredients={ingredients} />

            <section className="container mx-auto px-4 pb-6 bg-clip-content bg-background">
                <div className="relative">
                    <svg
                        className="absolute left-3 top-1/2 -translate-y-1/2 w-5 h-5 text-muted-foreground"
                        fill="none"
                        stroke="currentColor"
                        viewBox="0 0 24 24"
                    >
                        <path
                            strokeLinecap="round"
                            strokeLinejoin="round"
                            strokeWidth={2}
                            d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z"
                        />
                    </svg>
                    <input
                        type="text"
                        placeholder="Buscar por nombre o ID..."
                        value={searchTerm}
                        onChange={(e) => setSearchTerm(e.target.value)}
                        className="w-full pl-10 pr-4 py-3 bg-card border border-border rounded-lg text-foreground placeholder-muted-foreground focus:outline-none focus:ring-2 focus:ring-primary focus:border-transparent"
                    />
                </div>
            </section>

            <IngredientsTable
                ingredients={filteredAndSortedIngredients}
                isLoading={isLoading}
                sortConfig={{
                    sortKey,
                    sortDirection,
                    onSort: handleSort,
                }}
            />
        </CommonLayout>
    );
};