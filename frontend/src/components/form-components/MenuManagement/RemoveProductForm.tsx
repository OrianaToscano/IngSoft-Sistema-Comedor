import type React from "react"
import {useState} from "react"

import {ProductAutocomplete} from "./ProductAutocomplete"
import {useToast} from "@/hooks/use-toast"
import {usePurchasableMenu} from "@/services/PurchasableServices"

export default function RemoveProductForm() {
    const [productId, setProductId] = useState<number | null>(null)
    const {toast} = useToast()
    const {data: products} = usePurchasableMenu()

    const handleSubmit = (e: React.FormEvent) => {
        e.preventDefault()

        if (productId === null) {
            toast({variant: "destructive", title: "Error", description: "Se debe seleccionar un producto a eliminar."})
            return
        }

        const selectedProduct = products?.find((p) => p.id === productId)
        const productName = selectedProduct?.name || "El producto seleccionado"

        console.log("Remove product with ID:", productId)

        toast({title: "Producto eliminado con éxito", description: `${productName} fue eliminado del menú.`})

        setProductId(null)
    }

    return (<form onSubmit={handleSubmit} className="space-y-4">
        <ProductAutocomplete
            value={productId}
            onValueChange={setProductId}
            label="Producto a eliminar"
            placeholder="Seleccionar producto..."
        />

        <button
            type="submit"
            className="bg-red-600 text-white px-4 py-2 rounded-md hover:bg-red-700 disabled:opacity-50 disabled:cursor-not-allowed"
            disabled={productId === null}
        >
            Eliminar producto
        </button>
    </form>)
}
