import {useEffect, useState} from "react"
import { useCart } from "@/contexts/CartContext"
import { useValidPromotions, useApplyPromotions } from "@/services/PromoServices"
import { OrderComparison, PromoShow } from "@/models/Promo.ts";
import { useCreateOrder } from "@/services/OrderService.ts";
import { OrderCreate } from "@/models/Order"
import { PaymentMethod } from "@/config/constants/payment-methods"

type ResultState =
    | { status: "idle" }
    | { status: "success" }
    | { status: "conflict"; unavailable: { id: number; name: string; amount: number }[] }
    | { status: "error"; message: string }

export const usePaymentFlow = (paymentMethod: PaymentMethod) => {
    const { items, removeUnavailableItems, clearCart, closeCart, getTotalPrice } = useCart()

    const [stage, setStage] = useState<0 | 1 | 2 | 3>(0)
    const [availablePromos, setAvailablePromos] = useState<PromoShow[]>([])
    const [selectedPromos, setSelectedPromos] = useState<PromoShow[]>([])
    const [result, setResult] = useState<ResultState>({ status: "idle" })
    const [validationError, setValidationError] = useState<string | null>(null)
    const [orderComparison, setOrderComparison] = useState<OrderComparison | null>(null)

    useEffect(() => {
        if (result.status === "conflict") {
            const conflictResult = result as { status: "conflict"; unavailable: { id: number; name: string; amount: number }[] }
            removeUnavailableItems(conflictResult.unavailable)
        }
    }, [result, removeUnavailableItems])

    const total = getTotalPrice()

    const { mutateAsync: getValidPromos, isPending: isLoadingPromos } = useValidPromotions()
    const { mutateAsync: applyPromos, isPending: isLoadingApply } = useApplyPromotions()
    const { mutateAsync: createOrder, isPending: isLoadingCreate } = useCreateOrder()

    const createOrderPayload = (): OrderCreate => ({
        total,
        purchasables: items.map(item => ({
            id: item.purchasable.id,
            name: item.purchasable.name,
            amount: item.quantity
        }))
    })

    const loadValidPromotions = () => {
        const orderPayload = createOrderPayload()
        getValidPromos(orderPayload)
            .then(promotions => {
                const activePromos = promotions.filter(promo => promo.active)
                setAvailablePromos(activePromos)
                setSelectedPromos([])
            })
            .catch(() => setValidationError('Error al cargar las promociones disponibles'))
    }

    const togglePromo = (promo: PromoShow) => {
        setSelectedPromos(prev =>
            prev.some(p => p.id === promo.id)
                ? prev.filter(p => p.id !== promo.id)
                : [...prev, promo]
        )
    }

    const getPromoOrder = (promo: PromoShow): number | null => {
        const idx = selectedPromos.findIndex((p) => p.id === promo.id)
        return idx >= 0 ? idx + 1 : null
    }

    const attemptAdvanceToLoader = () => {
        setValidationError(null)
        setStage(1)

        const orderPayload = createOrderPayload()

        applyPromos({
            order: orderPayload,
            promoIds: selectedPromos.map(p => p.id),
            paymentMethod
        })
            .then(comparison => {
                setOrderComparison(comparison)
                setStage(2)
            })
            .catch(() => {
                setValidationError('Error al aplicar las promociones')
                setStage(0)
            })
    }

    const handleConfirmOrder = () => {
        setValidationError(null)

        if (!orderComparison) {
            setValidationError('No hay orden para confirmar')
            return
        }

        createOrder(orderComparison.newOrder)
            .then(() => {
                setResult({ status: "success" })
                setStage(3)
            })
            .catch((error: { data?: { filteredPurchasables: { id: number; name: string; amount: number }[] };
                             status?: number;
                             message: string
            }) => {
                const apiError = error as {
                    data?: { filteredPurchasables: { id: number; name: string; amount: number }[] }
                    status?: number
                    message: string
                }

                if (apiError.status === 409) {
                    const unavailable = apiError.data?.filteredPurchasables || []
                    setResult({ status: "conflict", unavailable })
                } else {
                    setResult({ status: "error", message: apiError.message || "Error al confirmar la orden" })
                }
                setStage(3)
                closeCart()
            })
    }

    const confirmFinalSuccess = () => {
        clearCart()
        closeCart()
    }

    const getProductChanges = (item: OrderComparison['items'][0]) => ({
        isNew: item.originalAmount === 0 && item.currentAmount > 0,
        quantityChanged: item.originalAmount !== item.currentAmount,
        priceChanged: item.originalTotalPrice !== item.currentTotalPrice
    })

    const resetState = () => {
        setStage(0)
        setAvailablePromos([])
        setSelectedPromos([])
        setResult({ status: "idle" })
        setValidationError(null)
        setOrderComparison(null)
    }

    return {
        stage,
        setStage,
        selectedPromos,
        availablePromos,
        result,
        validationError,
        orderComparison,
        isLoadingPromos,
        isLoadingApply,
        isLoadingCreate,
        total,
        items,
        loadValidPromotions,
        togglePromo,
        getPromoOrder,
        attemptAdvanceToLoader,
        handleConfirmOrder,
        confirmFinalSuccess,
        getProductChanges,
        resetState
    }
}