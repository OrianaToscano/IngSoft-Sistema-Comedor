import {Badge} from "@/components/ui/Badge"

import {Ingredient} from "@/models/Ingredient";

type RowProps = {
    ingredient: Ingredient;
}

const getStockStatus = (ingredient: Ingredient) => {
    const percentage = (ingredient.stock / ingredient.minimumStock) * 100
    if (percentage <= 50) return "critical"
    if (percentage <= 100) return "low"
    return "good"
}

export const IngredientRow = ({ingredient}: RowProps) => {
    const getStockBadge = (ingredient: Ingredient) => {
        const status = getStockStatus(ingredient)
        if (status === "critical") {
            return <Badge variant="destructive">Stock Crítico</Badge>
        }
        if (status === "low") {
            return <Badge variant="warning">Stock Bajo</Badge>
        }
        return <Badge variant="success">Stock OK</Badge>
    }

    return (
        <tr key={ingredient.id} className="hover:bg-muted/30 transition-colors">
            <td className="px-6 py-4 text-sm font-mono text-muted-foreground">{ingredient.id}</td>
            <td className="px-6 py-4 text-sm font-medium text-foreground">{ingredient.name}</td>
            <td className="px-6 py-4 text-sm">
                <span className="font-semibold text-primary">{ingredient.stock}</span>
            </td>
            <td className="px-6 py-4 text-sm text-foreground/80">{ingredient.minimumStock}</td>
            <td className="px-6 py-4 text-sm text-muted-foreground">{ingredient.unit}</td>
            <td className="px-6 py-4">{getStockBadge(ingredient)}</td>
        </tr>
    )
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
