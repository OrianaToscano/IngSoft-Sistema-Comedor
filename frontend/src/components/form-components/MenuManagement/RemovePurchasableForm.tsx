import type React from "react"
import {useState} from "react"

import {PurchasableAutocomplete} from "./PurchasableAutocomplete"
import {useToast} from "@/hooks/use-toast"
import {useDeletePurchasable} from "@/services/PurchasableServices"
import {ZodError} from "zod"

export default function RemovePurchasableForm() {
    const [purchasableId, setPurchasableId] = useState<number | null>(null)
    const {toast} = useToast()

    const remove = useDeletePurchasable()

    const handleSubmit = (e: React.FormEvent) => {
        e.preventDefault()

        if (purchasableId === null) {
            toast({variant: "destructive", title: "Error", description: "Se debe seleccionar un producto a eliminar."})
            return
        }

        try {
            remove.mutate(purchasableId, {
                onSuccess: () => {
                    toast({title: "Producto eliminado correctamente"})
                    setPurchasableId(null)
                }, onError: (err: any) => {
                    toast({
                        variant: "destructive", title: "Error al eliminar", description: String(err?.message ?? err)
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
            value={purchasableId}
            onValueChange={setPurchasableId}
            label="Combo o producto a eliminar"
            placeholder="Seleccionar combo o producto..."
        />

        <button
            type="submit"
            className="bg-red-600 text-white px-4 py-2 rounded-md hover:bg-red-700 disabled:opacity-50 disabled:cursor-not-allowed"
            disabled={remove.isPending || purchasableId === null}
        >
            {remove.isPending ? "Eliminando..." : "Eliminar combo o producto"}
        </button>
    </form>)
}
