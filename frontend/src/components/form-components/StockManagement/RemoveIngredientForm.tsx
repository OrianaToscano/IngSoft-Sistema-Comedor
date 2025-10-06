import type React from "react"
import {useState} from "react"

import {IngredientAutocomplete} from "./IngredientAutocomplete"
import {useIngredientStock} from "@/services/IngredientsServices"
import {useToast} from "@/hooks/use-toast"

export default function RemoveIngredientForm() {
    const [ingredientId, setIngredientId] = useState<number | null>(null)
    const {data: ingredients} = useIngredientStock()
    const {toast} = useToast()

    const handleSubmit = (e: React.FormEvent) => {
        e.preventDefault()

        if (ingredientId === null) {
            toast({
                variant: "destructive", title: "Error", description: "Se debe seleccionar un ingrediente a eliminar."
            })
            return
        }

        const selectedIngredient = ingredients?.find((p) => p.id === ingredientId)
        const ingredientName = selectedIngredient?.name || "El ingrediente seleccionado"

        console.log("Remove ingredient with ID:", ingredientId)

        toast({
            title: "Ingrediente eliminado con éxito", description: `${ingredientName} fue eliminado del inventario.`
        })

        setIngredientId(null)
    }

    return (<form onSubmit={handleSubmit} className="space-y-4">
        <IngredientAutocomplete
            value={ingredientId}
            onValueChange={setIngredientId}
            label="Ingrediente a eliminar"
            placeholder="Seleccionar ingrediente..."
        />

        <button
            type="submit"
            className="bg-red-600 text-white px-4 py-2 rounded-md hover:bg-red-700 disabled:opacity-50 disabled:cursor-not-allowed"
            disabled={ingredientId === null}
        >
            Eliminar ingrediente
        </button>
    </form>)
}
