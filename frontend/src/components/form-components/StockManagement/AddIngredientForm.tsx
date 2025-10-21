import type React from "react"
import {useState} from "react"
import {UnitSelectAutocomplete} from "./UnitSelectAutocomplete"
import {useToast} from "@/hooks/use-toast"
import {useCreateIngredient} from "@/services/IngredientsServices.ts"
import {IngredientInput, IngredientInputSchema} from "@/models/Ingredient.ts"
import {ZodError} from "zod"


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


const buildScheme = (ingredient: Ingredient): { payload: IngredientInput | null, errorMessage: string | null } => {
    const rawPayload: IngredientInput = {
        name: ingredient.name,
        stock: Number.parseInt(ingredient.stock || "0"),
        unit: ingredient.unit,
        minimumStock: Number.parseInt(ingredient.minimumStock || "0"),
    }

    try {
        const validated = IngredientInputSchema.parse(rawPayload)
        return {payload: validated, errorMessage: null}
    } catch (error) {
        if (error instanceof ZodError) {
            const first = error.issues?.[0]
            return {payload: null, errorMessage: first?.message ?? "Error de formato de datos."}
        }
        return {payload: null, errorMessage: "Error desconocido de validación."}
    }
}

export default function AddIngredientForm() {
    const [name, setName] = useState("")
    const [stock, setStock] = useState("")
    const [unit, setUnit] = useState("")
    const [minimumStock, setMinimumStock] = useState("")
    const {toast} = useToast()

    const create = useCreateIngredient()

    const resetForm = () => {
        setName("")
        setStock("")
        setUnit("")
        setMinimumStock("")
    }

    const handleSubmit = (e: React.FormEvent) => {
        e.preventDefault()

        const ingredient: Ingredient = {
            name, stock, unit, minimumStock,
        }

        const businessError = validateBusinessRules(ingredient)
        if (businessError) {
            toast({variant: "destructive", title: "Error de Negocio", description: businessError})
            return
        }

        const {payload, errorMessage: schemaError} = buildScheme(ingredient)

        if (schemaError) {
            toast({variant: "destructive", title: "Error de Validación", description: schemaError})
            return
        }

        create.mutate(payload!, {
            onSuccess: () => {
                toast({title: "Ingrediente agregado con éxito", description: `${name} fue agregado al inventario.`})
                resetForm()
            }, onError: (err: any) => {
                toast({
                    variant: "destructive",
                    title: "Error al agregar ingrediente",
                    description: String(err?.message ?? "No se pudo conectar al servidor.")
                })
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
            disabled={!name || !stock || !unit || !minimumStock}
        >
            Agregar ingrediente
        </button>
    </form>)
}
