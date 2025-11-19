import { OrderCreate, OrderCreateSchema } from "@/models/Order"
import { CartItem } from "@/contexts/CartContext"
import { useState } from "react"
import { useCreateOrder } from "@/services/OrderService"

type SubmissionResult =
    | { status: "success" }
    | { status: "conflict"; unavailable: { id: number; name: string; amount: number }[] }
    | { status: "error"; message: string }

export type OrderCandidate = {
    purchasables: CartItem[]
    total: number
}

export const validateBusinessRules = (order: OrderCandidate): string | null => {
    if (order.total <= 0) {
        return "El precio total de la compra debe ser mayor a 0"
    }
    if (order.purchasables.length === 0) {
        return "Se debe agregar al menos un producto al carrito"
    }
    for (const cartItem of order.purchasables) {
        const quantity = Number(cartItem.quantity)
        if (isNaN(quantity) || quantity <= 0) {
            return `La cantidad para el producto "${cartItem.purchasable.name}" debe ser positiva`
        }
    }
    return null
}

export const buildSchema = (order: OrderCandidate): { payload: OrderCreate | null; errorMessage: string | null } => {
    const rawPayload = {
        total: order.total,
        purchasables: order.purchasables.map(p => ({
            id: p.purchasable.id,
            name: p.purchasable.name,
            amount: p.quantity
        }))
    }

    const result = OrderCreateSchema.safeParse(rawPayload)
    if (result.success) {
        return { payload: result.data, errorMessage: null }
    }
    const first = result.error.issues?.[0]
    return { payload: null, errorMessage: first?.message ?? "Error de formato de datos" }
}

export const useOrderSubmission = () => {
    const [isSubmitting, setIsSubmitting] = useState(false)
    const createOrder = useCreateOrder()

    const submitOrder = async (items: CartItem[], total: number): Promise<SubmissionResult> => {
        setIsSubmitting(true)

        try {
            const orderCandidate: OrderCandidate = { purchasables: items, total }

            const businessError = validateBusinessRules(orderCandidate)
            if (businessError) {
                return { status: "error", message: businessError }
            }

            const { payload, errorMessage } = buildSchema(orderCandidate)
            if (errorMessage || !payload) {
                return { status: "error", message: errorMessage ?? "Error de datos" }
            }

            await createOrder.mutateAsync(payload)
            return { status: "success" }

        } catch (error) {
            const apiError = error as {
                data?: {
                    filteredPurchasables: { id: number; name: string; amount: number }[]
                }
                status?: number
                message: string
            }

            if (apiError.status === 409) {
                const unavailable = apiError.data?.filteredPurchasables || []
                return { status: "conflict", unavailable }
            }

            return { status: "error", message: apiError.message || "Error al completar la orden" }
        } finally {
            setIsSubmitting(false)
        }
    }

    return { submitOrder, isSubmitting }
}