import type React from "react"
import {useState} from "react"

import type {IngredientWithQuantity} from "./IngredientsAutocomplete"
import {IngredientsAutocomplete} from "./IngredientsAutocomplete"
import {useToast} from "@/hooks/use-toast"

export default function AddProductForm() {
    const [productName, setProductName] = useState("")
    const [price, setPrice] = useState("")
    const [ingredients, setIngredients] = useState<IngredientWithQuantity[]>([])
    const {toast} = useToast()

    const handleSubmit = (e: React.FormEvent) => {
        e.preventDefault()

        if (Number.parseFloat(price) < 0) {
            toast({variant: "destructive", title: "Error", description: "El precio no puede ser negativo."})
            return
        }

        const ingredientsWithQuantity = ingredients.map(ing => ({id: ing.id, quantity: ing.quantity}))
        console.log("New product:", {productName, price, ingredientsWithQuantity})

        toast({title: "Producto agregado con éxito", description: `${productName} fue agregado al menú.`})

        setProductName("")
        setPrice("")
        setIngredients([])
    }

    return (<form onSubmit={handleSubmit} className="space-y-4">
        <div>
            <label className="block text-sm font-medium mb-1" htmlFor="productName">Nombre</label>
            <input
                id="productName"
                type="text"
                className="border rounded-md p-2 w-full"
                value={productName}
                onChange={(e) => setProductName(e.target.value)}
                required
            />
        </div>

        <div>
            <label className="block text-sm font-medium mb-1" htmlFor="price">Precio</label>
            <input
                id="price"
                type="number"
                step="0.01"
                className="border rounded-md p-2 w-full"
                value={price}
                onChange={(e) => setPrice(e.target.value)}
                required
            />
        </div>

        <IngredientsAutocomplete
            selectedIngredients={ingredients}
            onSelectedIngredientsChange={setIngredients}
            label="Ingredientes y stock necesario"
            placeholder="Buscar y agregar ingredientes..."
        />

        <button
            type="submit"
            className="bg-blue-600 text-white px-4 py-2 rounded-md hover:bg-blue-700 disabled:opacity-50 disabled:cursor-not-allowed"
            disabled={!productName || !price}
        >
            Agregar producto
        </button>
    </form>)
}
