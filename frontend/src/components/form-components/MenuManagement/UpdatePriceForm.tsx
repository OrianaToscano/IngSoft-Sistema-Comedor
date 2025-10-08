import type React from "react"
import {useState} from "react"

import {PriceUpdateSchema} from "@/models/Purchasable"
import {PurchasableAutocomplete} from "./PurchasableAutocomplete"
import {useToast} from "@/hooks/use-toast"
import {useUpdatePurchasable} from "@/services/PurchasableServices"
import {ZodError} from "zod"

export default function UpdatePriceForm() {
    const [productId, setProductId] = useState<number | null>(null)
    const [newPrice, setPrice] = useState("")
    const {toast} = useToast()

    const update = useUpdatePurchasable()

    const handleSubmit = (e: React.FormEvent) => {
        e.preventDefault()

        if (productId === null) {
            toast({variant: "destructive", title: "Error", description: "Seleccioná un producto"})
            return
        }

        const payload = {newPrice: Number.parseFloat(newPrice)}

        try {
            const validated = PriceUpdateSchema.parse(payload)
            update.mutate({id: productId, data: validated}, {
                onSuccess: () => {
                    toast({title: "Precio actualizado correctamente"})
                    setProductId(null)
                    setPrice("")
                }, onError: (err: any) => {
                    toast({
                        variant: "destructive", title: "Error al actualizar", description: String(err?.message ?? err)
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
        <PurchasableAutocomplete
            value={productId}
            onValueChange={setProductId}
            label="Combo o producto a actualizar"
            placeholder="Seleccionar combo o producto..."
        />

        <div>
            <label className="block text-sm font-medium mb-1" htmlFor="newPrice">Nuevo precio</label>
            <input
                id="newPrice"
                type="number"
                step="0.01"
                className="border rounded-md p-2 w-full"
                value={newPrice}
                onChange={(e) => setPrice(e.target.value)}
                required
            />
        </div>

        <div>
            <button
                type="submit"
                className="bg-blue-600 text-white px-4 py-2 rounded-md hover:bg-blue-700 disabled:opacity-50 disabled:cursor-not-allowed"
                disabled={update.isPending || productId === null || !newPrice}
            >
                {update.isPending ? "Actualizando..." : "Actualizar precio"}
            </button>
        </div>
    </form>)
}
