import type React from "react"
import {useState} from "react"

import {IngredientStockUpdate, IngredientStockUpdateSchema} from "@/models/Ingredient"
import {IngredientAutocomplete} from "../AutoCompleteInputs/IngredientAutocomplete.tsx"
import {useFormToasts} from "@/hooks/use-form-toasts"
import {useUpdateIngredient} from "@/services/IngredientsServices"


interface Ingredient {
    id: number | null
    stock: string
}


const validateBusinessRules = (ingredient: Ingredient): string | null => {
    if (ingredient.id === null) {
        return "Se debe seleccionar un ingrediente"
    }
    if (Number.parseFloat(ingredient.stock) <= 0) {
        return "Se debe ingresar una cantidad positiva mayor a cero"
    }
    if (isNaN(Number.parseFloat(ingredient.stock)) || ingredient.stock.trim() === "") {
        return "Se debe ingresar una cantidad válida"
    }
    return null
}


const buildSchema = (stock: number): { data: IngredientStockUpdate | null, errorMessage: string | null } => {
    const payload = {stock: stock}
    const result = IngredientStockUpdateSchema.safeParse(payload)
    if (result.success) {
        return {data: result.data, errorMessage: null}
    }
    const first = result.error.issues?.[0]
    return {data: null, errorMessage: first?.message ?? "Error de formato de datos"}
}


export default function UpdateStockForm() {
    const [ingredientId, setIngredientId] = useState<number | null>(null)
    const [currentStock, setCurrentStock] = useState<number | null>(null)
    const [newStock, setNewStock] = useState("")
    const {showBusinessError, showSchemaError, showApiError, showSuccessToast} = useFormToasts()
    const update = useUpdateIngredient()

    const resetForm = () => {
        setCurrentStock(null)
        setIngredientId(null)
        setNewStock("")
    }

    const handleIncrementStock = (e: React.FormEvent) => {
        e.preventDefault()

        const ingredient: Ingredient = {id: ingredientId, stock: newStock}

        const businessError = validateBusinessRules(ingredient)
        if (businessError) {
            showBusinessError(businessError)
            return
        }

        const {data: data, errorMessage: schemaError} = buildSchema(Number.parseFloat(ingredient.stock))
        if (schemaError) {
            showSchemaError(schemaError)
            return
        }

        update.mutate({id: ingredient.id!, data: data!}, {
            onSuccess: () => {
                showSuccessToast("Stock incrementado correctamente")
                resetForm()
            }, onError: (error) => {
                showApiError(error, "Error al incrementar el stock")
            }
        })
    }

    const handleDecrementStock = (e: React.FormEvent) => {
        e.preventDefault()

        const ingredient: Ingredient = {id: ingredientId, stock: newStock}

        const businessError = validateBusinessRules(ingredient)
        if (businessError) {
            showBusinessError(businessError)
            return
        }

        const rawAmount = Number.parseFloat(newStock)
        if (currentStock === undefined || currentStock === null) {
            showBusinessError("No se pudo obtener el stock actual para validar el decremento")
            return
        }
        if (rawAmount > currentStock) {
            showBusinessError(`La cantidad a decrementar (${rawAmount}) es mayor que el stock actual (${currentStock})`)
            return
        }

        const {data: data, errorMessage: schemaError} = buildSchema(-1 * Number.parseFloat(ingredient.stock))
        if (schemaError) {
            showSchemaError(schemaError)
            return
        }

        update.mutate({id: ingredient.id!, data: data!}, {
            onSuccess: () => {
                showSuccessToast("Stock decrementado correctamente")
                resetForm()
            }, onError: (error) => {
                showApiError(error, "Error al decrementar el stock")
            }
        })
    }

    return (<form onSubmit={(e) => e.preventDefault()} className="space-y-4">
        <IngredientAutocomplete
            value={ingredientId}
            onValueChange={(id, stock) => {
                setIngredientId(id)
                setCurrentStock(stock)
            }}
            label="Ingrediente a actualizar"
            placeholder="Seleccionar ingrediente..."
        />

        <div>
            <label className="block text-sm font-medium mb-1" htmlFor="newStock">Cantidad a
                incrementar/decrementar</label>
            <input
                id="newStock"
                type="number"
                className="border rounded-md p-2 w-full"
                value={newStock}
                onChange={(e) => setNewStock(e.target.value)}
                required
            />
        </div>

        <div className="flex gap-4">
            <button
                type="button"
                onClick={handleIncrementStock}
                className="bg-blue-600 text-white px-4 py-2 rounded-md hover:bg-blue-700 disabled:opacity-50 disabled:cursor-not-allowed"
                disabled={update.isPending || ingredientId === null || !newStock}
            >
                {update.isPending ? "Actualizando..." : "Incrementar stock"}
            </button>

            <button
                type="button"
                onClick={handleDecrementStock}
                className="bg-red-600 text-white px-4 py-2 rounded-md hover:bg-red-700 disabled:opacity-50 disabled:cursor-not-allowed"
                disabled={update.isPending || ingredientId === null || !newStock}
            >
                {update.isPending ? "Actualizando..." : "Decrementar stock"}
            </button>
        </div>
    </form>)
}
