import type React from "react"
import {useState} from "react"

import {IngredientAutocomplete} from "./IngredientAutocomplete"
import {useIngredientStock} from "@/services/IngredientsServices"
import {useToast} from "@/hooks/use-toast"

export default function UpdateStockForm() {
    const [ingredientId, setIngredientId] = useState<number | null>(null)
    const [newStock, setNewStock] = useState("")
    const {data: ingredients} = useIngredientStock()
    const {toast} = useToast()

    const handleSubmit = (e: React.FormEvent) => {
        e.preventDefault()

        if (Number.parseFloat(newStock) < 0) {
            toast({variant: "destructive", title: "Error", description: "El precio no puede ser negativo"})
            return
        }

        const selectedIngredient = ingredients?.find((p) => p.id === ingredientId)
        const ingredientName = selectedIngredient?.name || "el ingrediente"

        console.log("Update stock for ingredient:", {ingredientId, newStock})

        toast({title: "Precio actualizado con éxito", description: `El precio de ${ingredientName} fue actualizado.`})

        setIngredientId(null)
        setNewStock("")
    }

    return (<form onSubmit={handleSubmit} className="space-y-4">
        <IngredientAutocomplete
            value={ingredientId}
            onValueChange={setIngredientId}
            label="Ingrediente a actualizar"
            placeholder="Seleccionar ingrediente..."
        />

        <div>
            <label className="block text-sm font-medium mb-1" htmlFor="newStock">Nuevo stock</label>
            <input
                id="newStock"
                type="number"
                step="0.01"
                className="border rounded-md p-2 w-full"
                value={newStock}
                onChange={(e) => setNewStock(e.target.value)}
                required
            />
        </div>

        <button
            type="submit"
            className="bg-blue-600 text-white px-4 py-2 rounded-md hover:bg-blue-700 disabled:opacity-50 disabled:cursor-not-allowed"
            disabled={ingredientId === null || !newStock}
        >
            Actualizar stock
        </button>
    </form>)
}
