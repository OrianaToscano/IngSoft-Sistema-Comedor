import type React from "react"
import {useState} from "react"

import {IngredientAutocomplete} from "./IngredientAutocomplete"
import {useDeleteIngredient} from "@/services/IngredientsServices"
import {useToast} from "@/hooks/use-toast"


const validateDeletionRules = (ingredientId: number | null): string | null => {
    if (ingredientId === null) {
        return "Se debe seleccionar un ingrediente a eliminar"
    }
    return null
}


export default function RemoveIngredientForm() {
    const [ingredientId, setIngredientId] = useState<number | null>(null)
    const {toast} = useToast()

    const remove = useDeleteIngredient()

    const handleSubmit = (e: React.FormEvent) => {
        e.preventDefault()

        const businessError = validateDeletionRules(ingredientId)
        if (businessError) {
            toast({variant: "destructive", title: "Error de Negocio", description: businessError})
            return
        }

        remove.mutate(ingredientId!, {
            onSuccess: () => {
                toast({title: "Ingrediente eliminado correctamente"})
                setIngredientId(null)
            }, onError: (error: any) => {
                toast({
                    variant: "destructive",
                    title: "Error al eliminar",
                    description: String(error?.message ?? "No se pudo conectar al servidor")
                })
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
