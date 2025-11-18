import type React from "react"
import {useMemo, useState} from "react"

import {PromoAutocomplete} from "@/components/form-components/AutoCompleteInputs/PromoAutocomplete.tsx"
import {useFormToasts} from "@/hooks/use-form-toasts"
import {useChangePromoStatus} from "@/services/PromoServices.ts";


export default function UpdatePromoStatusForm() {
    const [selectedPromo, setSelectedPromo] = useState<{ id: number, active: boolean, name: string} | null>(null)
    const {showBusinessError, showApiError, showSuccessToast} = useFormToasts()
    const update = useChangePromoStatus()

    const handleSubmit = (e: React.FormEvent) => {
        e.preventDefault()

        if (!selectedPromo) {
            showBusinessError("Se debe seleccionar una promo")
            return
        }

        update.mutate(selectedPromo.id, {
            onSuccess: () => {
                showSuccessToast("Estado de la promoción actualizado correctamente")
                setSelectedPromo(null)
            }, onError: (error) => {
                showApiError(error, "Error al actualizar el estado de la promoción")
            }
        })
    }

    const {text, colorClass} = useMemo(() => {
        if (!selectedPromo?.active) {
            return {text: "Activar promoción", colorClass: "bg-emerald-600 hover:bg-emerald-700"}
        }else {
            return {text: "Desactivar promoción", colorClass: "bg-red-600 hover:bg-red-700"}
        }
    }, [selectedPromo?.active])

    return (<form onSubmit={handleSubmit} className="space-y-4">
        <PromoAutocomplete
            value={selectedPromo?.id ?? null}

            onValueChange={(id, active, name) => {
                if (id && active !== null && name) {
                    setSelectedPromo({id, active, name})
                } else {
                    setSelectedPromo(null)
                }
            }}
            label="Promoción a activar/desactivar"
            placeholder="Seleccionar promoción..."
        />

        <button
            type="submit"
            className={`text-white px-4 py-2 rounded-md disabled:opacity-50 disabled:cursor-not-allowed ${colorClass}`}
            disabled={selectedPromo === null || update.isPending}
        >
            {update.isPending ? "Actualizando..." : text}
        </button>
    </form>)
}
