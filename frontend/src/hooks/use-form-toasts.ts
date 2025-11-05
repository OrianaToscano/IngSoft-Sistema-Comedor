import {useToast} from "@/hooks/use-toast"


export const useFormToasts = () => {
    const {toast} = useToast()

    const showBusinessError = (description: string) => {
        toast({variant: "destructive", title: "Error de negocio", description})
    }

    const showSchemaError = (description: string) => {
        toast({variant: "destructive", title: "Error de validación", description})
    }

    const showApiError = (error: Error, title: string = "Error en la operación") => {
        toast({
            variant: "destructive", title, description: String(error?.message ?? "No se pudo conectar al servidor")
        })
    }

    const showSuccessToast = (title: string, description?: string) => {
        toast({title, description})
    }

    const showErrorToast = (title: string, description: string) => {
        toast({
            variant: "destructive", title, description
        })
    }

    return {showBusinessError, showSchemaError, showApiError, showSuccessToast, showErrorToast}
}
