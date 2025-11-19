import type React from "react"
import {useState} from "react"

import {PurchasableAutocomplete} from "../AutoCompleteInputs/PurchasableAutocomplete.tsx"
import {useFormToasts} from "@/hooks/use-form-toasts"
import {useDeletePurchasable} from "@/services/PurchasableServices"


const validateDeletionRules = (purchasableId: number | null): string | null => {
    if (purchasableId === null) {
        return "Se debe seleccionar un combo o producto a eliminar"
    }
    return null
}


export default function RemovePurchasableForm() {
    const [purchasableId, setPurchasableId] = useState<number | null>(null)
    const {showBusinessError, showApiError, showSuccessToast} = useFormToasts()
    const remove = useDeletePurchasable()

    const handleSubmit = (e: React.FormEvent) => {
        e.preventDefault()

        const businessError = validateDeletionRules(purchasableId)
        if (businessError) {
            showBusinessError(businessError)
            return
        }

        remove.mutate(purchasableId!, {
            onSuccess: () => {
                showSuccessToast("Producto eliminado correctamente")
                setPurchasableId(null)
            }, onError: (error) => {
                showApiError(error, "Error al eliminar el combo o producto")
            }
        })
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
