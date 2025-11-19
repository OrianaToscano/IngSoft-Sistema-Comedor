import type React from "react"
import {useState} from "react"

import {IngredientAutocomplete} from "@/components/form-components/AutoCompleteInputs/IngredientAutocomplete.tsx"
import {useDeleteIngredient} from "@/services/IngredientsServices"
import {useFormToasts} from "@/hooks/use-form-toasts"


const validateDeletionRules = (ingredientId: number | null): string | null => {
    if (ingredientId === null) {
        return "Se debe seleccionar un ingrediente a eliminar"
    }
    return null
}


export default function RemoveIngredientForm() {
    const [ingredientId, setIngredientId] = useState<number | null>(null)
    const {showBusinessError, showApiError, showSuccessToast} = useFormToasts()
    const remove = useDeleteIngredient()

    const handleSubmit = (e: React.FormEvent) => {
        e.preventDefault()

        const businessError = validateDeletionRules(ingredientId)
        if (businessError) {
            showBusinessError(businessError)
            return
        }

        remove.mutate(ingredientId!, {
            onSuccess: () => {
                showSuccessToast("Ingrediente eliminado correctamente")
                setIngredientId(null)
            }, onError: (error) => {
                showApiError(error, "Error al eliminar el ingrediente")
            }
        })
    }

    return (<form onSubmit={handleSubmit} className="space-y-4">
        <IngredientAutocomplete
            value={ingredientId}
            onValueChange={setIngredientId}
            label="Ingrediente a eliminar"
            placeholder="Seleccionar ingrediente..."
        />

        <button
            type="submit"
            className="bg-red-600 text-white px-4 py-2 rounded-md hover:bg-red-700 disabled:opacity-50 disabled:cursor-not-allowed"
            disabled={remove.isPending || ingredientId === null}
        >
            {remove.isPending ? "Eliminando..." : "Eliminar ingrediente"}
        </button>
    </form>)
}
