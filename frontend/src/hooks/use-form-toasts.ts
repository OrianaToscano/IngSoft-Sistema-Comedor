import {useToast, BackendError} from "@/hooks/use-toast"
import { getErrorMessage } from "@/config/constants/error-map.ts"



export const useFormToasts = () => {
    const {toast} = useToast()

    const showBusinessError = (description: string) => {
        toast({variant: "destructive", title: "Error de negocio", description})
    }

    const showSchemaError = (description: string) => {
        toast({variant: "destructive", title: "Error de validación", description})
    }

    const showApiError = (error: BackendError, title: string = "Error en la operación") => {
        const backendMessage = error?.response?.data?.message || error?.message
        const translatedMessage = getErrorMessage(backendMessage || "Error desconocido")
        toast({
            variant: "destructive",
            title,
            description: translatedMessage
        })
    }

    const showSuccessToast = (title: string, description?: string) => {
        toast({title, description})
    }

    const showErrorToast = (title: string, description: string) => {
        toast({
            variant: "destructive",
            title,
            description
        })
    }

    return {showBusinessError, showSchemaError, showApiError, showSuccessToast, showErrorToast}
}