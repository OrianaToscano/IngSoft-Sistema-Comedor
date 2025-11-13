import type React from "react"
import {useState} from "react"

import {UnitSelectAutocomplete} from "../AutoCompleteInputs/UnitSelectAutocomplete.tsx"
import {useFormToasts} from "@/hooks/use-form-toasts"
import {useCreateIngredient} from "@/services/IngredientsServices.ts"
import {IngredientInput, IngredientInputSchema} from "@/models/Ingredient.ts"


interface Ingredient {
    name: string
    stock: string
    unit: string
    minimumStock: string
}


const validateBusinessRules = (ingredient: Ingredient): string | null => {
    if (Number.parseInt(ingredient.stock) < 0) {
        return "El stock no puede ser negativo."
    }
    if (!ingredient.unit) {
        return "Se debe seleccionar una unidad."
    }
    if (Number.parseInt(ingredient.minimumStock) < 0) {
        return "El stock mínimo no puede ser negativo."
    }
    return null
}


const buildSchema = (ingredient: Ingredient): { payload: IngredientInput | null, errorMessage: string | null } => {
    const rawPayload: IngredientInput = {
        name: ingredient.name,
        stock: Number.parseInt(ingredient.stock || "0"),
        unit: ingredient.unit,
        minimumStock: Number.parseInt(ingredient.minimumStock || "0"),
    }
    const result = IngredientInputSchema.safeParse(rawPayload)
    if (result.success) {
        return {payload: result.data, errorMessage: null}
    } else {
        const first = result.error.issues?.[0]
        return {payload: null, errorMessage: first?.message ?? "Error de formato de datos"}
    }
}

export default function AddIngredientForm() {
    const [name, setName] = useState("")
    const [stock, setStock] = useState("")
    const [unit, setUnit] = useState("")
    const [minimumStock, setMinimumStock] = useState("")
    const {showBusinessError, showSchemaError, showApiError, showSuccessToast} = useFormToasts()
    const create = useCreateIngredient()

    const resetForm = () => {
        setName("")
        setStock("")
        setUnit("")
        setMinimumStock("")
    }

    const handleSubmit = (e: React.FormEvent) => {
        e.preventDefault()

        const ingredient: Ingredient = {name, stock, unit, minimumStock}

        const businessError = validateBusinessRules(ingredient)
        if (businessError) {
            showBusinessError(businessError)
            return
        }

        const {payload, errorMessage: schemaError} = buildSchema(ingredient)
        if (schemaError) {
            showSchemaError(schemaError)
            return
        }

        create.mutate(payload!, {
            onSuccess: () => {
                showSuccessToast("Ingrediente agregado con éxito", `${name} fue agregado al inventario`)
                resetForm()
            }, onError: (error) => {
                showApiError(error, "Error al agregar ingrediente")
            }
        })
    }

    return (<form onSubmit={handleSubmit} className="space-y-4">
        <div>
            <label className="block text-sm font-medium mb-1" htmlFor="ingredientName">Nombre</label>
            <input
                id="ingredientName"
                type="text"
                className="border rounded-md p-2 w-full"
                value={name}
                onChange={(e) => setName(e.target.value)}
                required
            />
        </div>

        <div>
            <label className="block text-sm font-medium mb-1" htmlFor="stock">Stock</label>
            <input
                id="stock"
                type="number"
                className="border rounded-md p-2 w-full"
                value={stock}
                onChange={(e) => setStock(e.target.value)}
                required
            />
        </div>

        <UnitSelectAutocomplete
            value={unit}
            onValueChange={setUnit}
            label="Unidad"
            placeholder="Seleccionar la unidad de medida..."
        />

        <div>
            <label className="block text-sm font-medium mb-1" htmlFor="minimumStock">Stock mínimo</label>
            <input
                id="minimumStock"
                type="number"
                className="border rounded-md p-2 w-full"
                value={minimumStock}
                onChange={(e) => setMinimumStock(e.target.value)}
                required
            />
        </div>

        <button
            type="submit"
            className="bg-blue-600 text-white px-4 py-2 rounded-md hover:bg-blue-700 disabled:opacity-50 disabled:cursor-not-allowed"
            disabled={create.isPending || !name || !stock || !unit || !minimumStock}
        >
            {create.isPending ? "Guardando..." : "Agregar ingrediente"}
        </button>
    </form>)
}
