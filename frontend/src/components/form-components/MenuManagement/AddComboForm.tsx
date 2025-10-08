import type React from "react"
import {useState} from "react"

import {ComboInputSchema} from "@/models/Purchasable"
import type {ProductWithQuantity} from "./ProductsAutocomplete"
import {ProductsAutocomplete} from "./ProductsAutocomplete"
import {useToast} from "@/hooks/use-toast"
import {useCreateCombo} from "@/services/PurchasableServices"
import {ZodError} from "zod"

export default function AddComboForm() {
    const [comboName, setComboName] = useState("")
    const [comboDescription, setComboDescription] = useState("")
    const [comboCategory, setComboCategory] = useState("")
    const [price, setPrice] = useState("")
    const [products, setProducts] = useState<ProductWithQuantity[]>([])
    const {toast} = useToast()

    const create = useCreateCombo()

    const handleSubmit = (e: React.FormEvent) => {
        e.preventDefault()

        const parsedPrice = Number.parseFloat(price || "0")

        const comboProducts = products.map(p => ({
            productId: p.id, neededAmount: Math.round(Number(p.quantity))
        }))

        const payload: Record<string, any> = {
            name: comboName,
            description: comboDescription,
            category: comboCategory,
            price: parsedPrice,
            products: comboProducts,
        }

        try {
            const validated = ComboInputSchema.parse(payload)

            create.mutate(validated, {
                onSuccess: () => {
                    toast({title: "Combo agregado con éxito"})
                    setComboName("")
                    setPrice("")
                    setProducts([])
                }, onError: (err: any) => {
                    toast({
                        variant: "destructive",
                        title: "Error al agregar combo",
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
            <label className="block text-sm font-medium mb-1" htmlFor="comboName">Nombre</label>
            <input
                id="comboName"
                type="text"
                className="border rounded-md p-2 w-full"
                value={comboName}
                onChange={(e) => setComboName(e.target.value)}
                required
            />
        </div>

        <div>
            <label className="block text-sm font-medium mb-1" htmlFor="comboDescription">Descripción</label>
            <input
                id="comboDescription"
                type="text"
                className="border rounded-md p-2 w-full"
                value={comboDescription}
                onChange={(e) => setComboDescription(e.target.value)}
                required
            />
        </div>

        <div>
            <label className="block text-sm font-medium mb-1" htmlFor="comboCategory">Categoría</label>
            <input
                id="comboCategory"
                type="text"
                className="border rounded-md p-2 w-full"
                value={comboCategory}
                onChange={(e) => setComboCategory(e.target.value)}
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

        <ProductsAutocomplete
            selectedProducts={products}
            onSelectedProductsChange={setProducts}
            label="Productos y cantidad necesaria"
            placeholder="Buscar y agregar productos..."
        />

        <div>
            <button
                type="submit"
                className="bg-blue-600 text-white px-4 py-2 rounded-md hover:bg-blue-700 disabled:opacity-50 disabled:cursor-not-allowed"
                disabled={create.isPending || !comboName || !price}
            >
                {create.isPending ? "Guardando..." : "Agregar combo"}
            </button>
        </div>
    </form>)
}
