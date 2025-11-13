import type React from "react"
import {useState} from "react"

import {PriceUpdate, PriceUpdateSchema} from "@/models/Purchasable"
import {PurchasableAutocomplete} from "../AutoCompleteInputs/PurchasableAutocomplete.tsx"
import {useFormToasts} from "@/hooks/use-form-toasts"
import {useUpdatePurchasable} from "@/services/PurchasableServices"


interface Purchasable {
    id: number | null
    price: string
}


const validateBusinessRules = (purchasable: Purchasable): string | null => {
    if (purchasable.id === null) {
        return "Se debe seleccionar un producto o combo"
    }
    if (isNaN(Number.parseFloat(purchasable.price)) || purchasable.price.trim() === "") {
        return "Se debe ingresar un precio válido"
    }
    if (Number.parseFloat(purchasable.price) < 0) {
        return "Se debe ingresar un precio positivo"
    }
    return null
}


const buildSchema = (price: number): { data: PriceUpdate | null, errorMessage: string | null } => {
    const payload = {newPrice: price}
    const result = PriceUpdateSchema.safeParse(payload)
    if (result.success) {
        return {data: result.data, errorMessage: null}
    }
    const first = result.error.issues?.[0]
    return {data: null, errorMessage: first?.message ?? "Error de formato de datos"}
}


export default function UpdatePriceForm() {
    const [productId, setProductId] = useState<number | null>(null)
    const [newPrice, setPrice] = useState("")
    const {showBusinessError, showSchemaError, showApiError, showSuccessToast} = useFormToasts()
    const update = useUpdatePurchasable()

    const resetForm = () => {
        setProductId(null)
        setPrice("")
    }

    const handleSubmit = (e: React.FormEvent) => {
        e.preventDefault()

        const purchasable: Purchasable = {id: productId, price: newPrice}

        const businessError = validateBusinessRules(purchasable)
        if (businessError) {
            showBusinessError(businessError)
            return
        }

        const {data: data, errorMessage: schemaError} = buildSchema(Number.parseFloat(purchasable.price))
        if (schemaError) {
            showSchemaError(schemaError)
            return
        }

        update.mutate({id: purchasable.id!, data: data!}, {
            onSuccess: () => {
                showSuccessToast("Precio actualizado correctamente")
                resetForm()
            }, onError: (error) => {
                showApiError(error, "Error al actualizar el precio")
            }
        })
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
