import type React from "react"
import {useState} from "react"

import {useToast} from "@/hooks/use-toast"
import {UnitSelectAutocomplete} from "./UnitSelectAutocomplete"

export default function AddIngredientForm() {
    const [ingredientName, setIngredientName] = useState("")
    const [stock, setStock] = useState("")
    const [unit, setUnit] = useState("")
    const [minimumStock, setMinimumStock] = useState("")
    const {toast} = useToast()

    const handleSubmit = (e: React.FormEvent) => {
        e.preventDefault()

        if (Number.parseFloat(stock) < 0) {
            toast({variant: "destructive", title: "Error", description: "El stock no puede ser negativo."})
            return
        }

        if (!unit) {
            toast({variant: "destructive", title: "Error", description: "Por favor,  seleccionar una unidad."})
            return
        }

        console.log("New ingredient:", {ingredientName, stock, unit, minimumStock})

        toast({title: "Ingrediente agregado con éxito", description: `${ingredientName} fue agregado al inventario.`})

        setIngredientName("")
        setStock("")
        setUnit("")
        setMinimumStock("")
    }

    return (<form onSubmit={handleSubmit} className="space-y-4">
        <div>
            <label className="block text-sm font-medium mb-1" htmlFor="ingredientName">Nombre</label>
            <input
                id="ingredientName"
                type="text"
                className="border rounded-md p-2 w-full"
                value={ingredientName}
                onChange={(e) => setIngredientName(e.target.value)}
                required
            />
        </div>

        <div>
            <label className="block text-sm font-medium mb-1" htmlFor="price">Stock</label>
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
            <label className="block text-sm font-medium mb-1" htmlFor="price">Stock mínimo</label>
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
            disabled={!ingredientName || !stock || !unit || !minimumStock}
        >
            Agregar ingrediente
        </button>
    </form>)
}
