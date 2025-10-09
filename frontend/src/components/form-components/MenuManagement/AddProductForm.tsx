import type React from "react"
import {useState} from "react"

import type {IngredientWithQuantity} from "./IngredientsAutocomplete"
import {IngredientsAutocomplete} from "./IngredientsAutocomplete"
import {useToast} from "@/hooks/use-toast"
import {useCreateProduct} from "@/services/PurchasableServices"
import {ProductInputSchema} from "@/models/Purchasable"
import {ZodError} from "zod"

export default function AddProductForm() {
    const [productName, setProductName] = useState("")
    const [productDescription, setProductDescription] = useState("")
    const [productCategory, setProductCategory] = useState("")
    const [price, setPrice] = useState("")
    const [ingredients, setIngredients] = useState<IngredientWithQuantity[]>([])
    const {toast} = useToast()

    const create = useCreateProduct()

    const handleSubmit = (e: React.FormEvent) => {
        e.preventDefault()

        const parsedPrice = Number.parseFloat(price || "0")

        const productIngredients = ingredients.map(ing => ({
            ingredientId: ing.id, neededAmount: Math.round(Number(ing.quantity))
        }))

        const payload: Record<string, any> = {
            name: productName,
            description: productDescription,
            category: productCategory,
            price: parsedPrice,
            ingredients: productIngredients,
        }

        try {
            const validated = ProductInputSchema.parse(payload)

            create.mutate(validated, {
                onSuccess: () => {
                    toast({title: "Producto agregado con éxito"})
                    setProductName("")
                    setPrice("")
                    setIngredients([])
                }, onError: (err: any) => {
                    toast({
                        variant: "destructive",
                        title: "Error al agregar producto",
                        description: String(err?.message ?? err)
                    })
                }
            })
        } catch (err) {
            if (err instanceof ZodError) {
                const first = err.issues?.[0]
                toast({variant: "destructive", title: "Validación", description: first?.message ?? "Datos inválidos"})
            } else {
                toast({variant: "destructive", title: "Error", description: String(err)})
            }
        }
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
            <label className="block text-sm font-medium mb-1" htmlFor="productDescription">Descripción</label>
            <input
                id="productDescription"
                type="text"
                className="border rounded-md p-2 w-full"
                value={productDescription}
                onChange={(e) => setProductDescription(e.target.value)}
                required
            />
        </div>

        <div>
            <label className="block text-sm font-medium mb-1" htmlFor="productCategory">Categoría</label>
            <input
                id="productCategory"
                type="text"
                className="border rounded-md p-2 w-full"
                value={productCategory}
                onChange={(e) => setProductCategory(e.target.value)}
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
            label="Ingredientes y cantidad necesaria"
            placeholder="Buscar y agregar ingredientes..."
        />

        <div>
            <button
                type="submit"
                className="bg-blue-600 text-white px-4 py-2 rounded-md hover:bg-blue-700 disabled:opacity-50 disabled:cursor-not-allowed"
                disabled={create.isPending || !productName || !price}
            >
                {create.isPending ? "Guardando..." : "Agregar producto"}
            </button>
        </div>
    </form>)
}
