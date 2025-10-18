import type React from "react"
import {useState} from "react"

import {IngredientStockUpdate, IngredientStockUpdateSchema} from "@/models/Ingredient"
import {IngredientAutocomplete} from "./IngredientAutocomplete"
import {useUpdateIngredient} from "@/services/IngredientsServices"
import {useToast} from "@/hooks/use-toast"
import {ZodError} from "zod"


interface Ingredient {
    id: number | null
    stock: string
}


const validateBusinessRules = (ingredient: Ingredient): string | null => {
    if (ingredient.id === null) {
        return "Se debe seleccionar un ingrediente"
    }

    if (Number.parseFloat(ingredient.stock) < 0) {
        return "El stock no puede ser negativo"
    }

    if (isNaN(Number.parseFloat(ingredient.stock)) || ingredient.stock.trim() === "") {
        return "Se debe ingresar un valor de stock válido"
    }

    return null
}


const buildSchema = (ingredient: Ingredient): { data: IngredientStockUpdate | null, errorMessage: string | null } => {
    const payload = {stock: Number.parseFloat(ingredient.stock)}

    try {
        const validated = IngredientStockUpdateSchema.parse(payload)
        return {data: validated, errorMessage: null}
    } catch (error) {
        if (error instanceof ZodError) {
            const first = error.issues?.[0]
            return {data: null, errorMessage: first?.message ?? "Error de formato de datos"}
        }
        return {data: null, errorMessage: "Error desconocido de validación"}
    }
}


export default function UpdateStockForm() {
    const [ingredientId, setIngredientId] = useState<number | null>(null)
    const [newStock, setNewStock] = useState("")
    const {toast} = useToast()

    const update = useUpdateIngredient()

    const resetForm = () => {
        setIngredientId(null)
        setNewStock("")
    }

    const handleSubmit = (e: React.FormEvent) => {
        e.preventDefault()

        const ingredient: Ingredient = {id: ingredientId, stock: newStock}

        const businessError = validateBusinessRules(ingredient)
        if (businessError) {
            toast({variant: "destructive", title: "Error de negocio", description: businessError})
            return
        }

        const {data: data, errorMessage: schemaError} = buildSchema(ingredient)

        if (schemaError) {
            toast({variant: "destructive", title: "Error de validación", description: schemaError})
            return
        }

        update.mutate({id: ingredient.id!, data: data!}, {
            onSuccess: () => {
                toast({title: "Stock actualizado correctamente"})
                resetForm()
            }, onError: (error: any) => {
                toast({
                    variant: "destructive",
                    title: "Error al actualizar el stock",
                    description: String(error?.message ?? "No se pudo conectar al servidor")
                })
            }
        })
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
            disabled={update.isPending || ingredientId === null || !newStock}
        >
            {update.isPending ? "Actualizando..." : "Actualizar stock"}
        </button>
    </form>)
}
