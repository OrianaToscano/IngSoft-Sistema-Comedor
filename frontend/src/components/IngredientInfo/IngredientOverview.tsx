import {Ingredient} from "@/models/Ingredient";

const getStockStatus = (ingredient: Ingredient) => {
    const percentage = (ingredient.stock / ingredient.minimumStock) * 100
    if (percentage <= 50) return "critical"
    if (percentage <= 100) return "low"
    return "good"
}

type AmountProps = {
    ingredients: Ingredient[]|undefined;
}

export const IngredientAmount = ({ingredients}: AmountProps) => {
    const totalIngredients = ingredients?.length;
    const lowStock = ingredients?.filter((ingredient) => getStockStatus(ingredient) === "low").length
    const criticalStock = ingredients?.filter((ingredient) => getStockStatus(ingredient) === "critical").length

    return (
        <section className="container mx-auto px-4 pb-6">
            <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
                <div className="bg-card border border-border rounded-lg p-6">
                    <p className="text-sm text-muted-foreground mb-2">Total Ingredientes</p>
                    <p className="text-3xl font-bold text-primary">{totalIngredients}</p>
                </div>
                <div className="bg-card border border-border rounded-lg p-6">
                    <p className="text-sm text-muted-foreground mb-2">Stock Bajo</p>
                    <p className="text-3xl font-bold text-yellow-500">{lowStock}</p>
                </div>
                <div className="bg-card border border-border rounded-lg p-6">
                    <p className="text-sm text-muted-foreground mb-2">Stock Crítico</p>
                    <p className="text-3xl font-bold text-destructive">{criticalStock}</p>
                </div>
            </div>
        </section>
    )
}