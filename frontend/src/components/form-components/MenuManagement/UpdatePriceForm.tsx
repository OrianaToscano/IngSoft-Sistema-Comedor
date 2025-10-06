import type React from "react"
import {useState} from "react"

import {ProductAutocomplete} from "./ProductAutocomplete"
import {useToast} from "@/hooks/use-toast"
import {usePurchasableMenu} from "@/services/PurchasableServices"

export default function UpdatePriceForm() {
    const [productId, setProductId] = useState<number | null>(null)
    const [newPrice, setNewPrice] = useState("")
    const {toast} = useToast()
    const {data: products} = usePurchasableMenu()

    const handleSubmit = (e: React.FormEvent) => {
        e.preventDefault()

        if (Number.parseFloat(newPrice) < 0) {
            toast({variant: "destructive", title: "Error", description: "El precio no puede ser negativo"})
            return
        }

        const selectedProduct = products?.find((p) => p.id === productId)
        const productName = selectedProduct?.name || "el producto"

        console.log("Update price for product:", {productId, newPrice})

        toast({title: "Precio actualizado con éxito", description: `El precio de ${productName} fue actualizado.`})

        setProductId(null)
        setNewPrice("")
    }

    return (<form onSubmit={handleSubmit} className="space-y-4">
        <ProductAutocomplete
            value={productId}
            onValueChange={setProductId}
            label="Producto a actualizar"
            placeholder="Seleccionar producto..."
        />

        <div>
            <label className="block text-sm font-medium mb-1" htmlFor="newPrice">Nuevo precio</label>
            <input
                id="newPrice"
                type="number"
                step="0.01"
                className="border rounded-md p-2 w-full"
                value={newPrice}
                onChange={(e) => setNewPrice(e.target.value)}
                required
            />
        </div>

        <button
            type="submit"
            className="bg-blue-600 text-white px-4 py-2 rounded-md hover:bg-blue-700 disabled:opacity-50 disabled:cursor-not-allowed"
            disabled={productId === null || !newPrice}
        >
            Actualizar precio
        </button>
    </form>)
}
