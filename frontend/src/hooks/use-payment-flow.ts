import { useCallback, useEffect, useState, useMemo } from "react"
import {CartItem, useCart} from "@/contexts/CartContext"
import { useValidPromotions, useApplyPromotions } from "@/services/PromoServices"
import {OrderComparison, PromoAppliedResult, PromoShow} from "@/models/Promo.ts"
import { useCreateOrder } from "@/services/OrderService.ts"
import { OrderCreate } from "@/models/Order"
import { PaymentMethod } from "@/config/constants/payment-methods"

type ResultState =
    | { status: "idle" }
    | { status: "success" }
    | { status: "conflict"; unavailable: { id: number; name: string; amount: number }[] }
    | { status: "error"; message: string }

interface ApiError {
    data?: { filteredPurchasables: { id: number; name: string; amount: number }[] }
    status?: number
    message: string
}

interface ProductChanges {
    isNew: boolean
    quantityChanged: boolean
    priceChanged: boolean
}

export interface CheckoutFlowReturn {
    stage: 0 | 1 | 2 | 3
    setStage: (stage: 0 | 1 | 2 | 3) => void
    selectedPromos: PromoShow[]
    availablePromos: PromoShow[]
    result: ResultState
    validationError: string | null
    appliedPromoResult: PromoAppliedResult | null
    isLoadingPromos: boolean
    isLoadingApply: boolean
    isLoadingCreate: boolean
    total: number
    items: CartItem[]
    loadValidPromotions: () => Promise<void>
    togglePromo: (promo: PromoShow) => void
    getPromoOrder: (promo: PromoShow) => number | null
    attemptAdvanceToLoader: () => Promise<void>
    handleConfirmOrder: () => Promise<void>
    confirmFinalSuccess: () => void
    getProductChanges: (item: OrderComparison['items'][0]) => ProductChanges
    getSavedMoney: () => number
    resetState: () => void
}

export const usePaymentFlow = (paymentMethod: PaymentMethod): CheckoutFlowReturn => {
    const { items, removeUnavailableItems, clearCart, closeCart, getTotalPrice } = useCart()

    const [stage, setStage] = useState<0 | 1 | 2 | 3>(0)
    const [availablePromos, setAvailablePromos] = useState<PromoShow[]>([])
    const [selectedPromos, setSelectedPromos] = useState<PromoShow[]>([])
    const [result, setResult] = useState<ResultState>({ status: "idle" })
    const [validationError, setValidationError] = useState<string | null>(null)
    const [appliedPromoResult, setAppliedPromoResult] = useState<PromoAppliedResult | null>(null)

    const total = getTotalPrice()

    const { mutateAsync: getValidPromos, isPending: isLoadingPromos } = useValidPromotions()
    const { mutateAsync: applyPromos, isPending: isLoadingApply } = useApplyPromotions()
    const { mutateAsync: createOrder, isPending: isLoadingCreate } = useCreateOrder()

    const createOrderPayload = useCallback((): OrderCreate => ({
        total,
        purchasables: items.map(item => ({
            id: item.purchasable.id,
            name: item.purchasable.name,
            amount: item.quantity
        })),
        paymentMethod
    }), [items, paymentMethod, total])

    const loadValidPromotions = useCallback(async (): Promise<void> => {
        const orderPayload = createOrderPayload()
        const promotions = await getValidPromos({ order: orderPayload })
        const activePromos = promotions.filter(promo => promo.active)
        setAvailablePromos(activePromos)
        setSelectedPromos([])
    }, [createOrderPayload, getValidPromos])

    const togglePromo = useCallback((promo: PromoShow) => {
        setSelectedPromos(prev =>
            prev.some(p => p.id === promo.id)
                ? prev.filter(p => p.id !== promo.id)
                : [...prev, promo]
        )
    }, [])

    const getPromoOrder = useCallback((promo: PromoShow): number | null => {
        const idx = selectedPromos.findIndex((p) => p.id === promo.id)
        return idx >= 0 ? idx + 1 : null
    }, [selectedPromos])

    const attemptAdvanceToLoader = useCallback(async (): Promise<void> => {
        setValidationError(null)
        setStage(1)

        const orderPayload = createOrderPayload()
        const comparison = await applyPromos({
            order: orderPayload,
            promoIds: selectedPromos.map(p => p.id),
            paymentMethod
        })

        setAppliedPromoResult(comparison)
        setStage(2)
    }, [applyPromos, createOrderPayload, paymentMethod, selectedPromos])

    const handleConfirmOrder = useCallback(async (): Promise<void> => {
        setValidationError(null)

        if (!appliedPromoResult) {
            setValidationError('No hay orden para confirmar')
            return
        }

        await createOrder(appliedPromoResult.order.newOrder)
            .then(() => {
                setResult({ status: "success" })
                setStage(3)
            })
            .catch((error: ApiError) => {
                if (error.status === 409) {
                    const unavailable = error.data?.filteredPurchasables || []
                    setResult({ status: "conflict", unavailable })
                } else {
                    setResult({
                        status: "error",
                        message: error.message || "Error al confirmar la orden"
                    })
                }
                setStage(3)
                closeCart()
            })
    }, [createOrder, appliedPromoResult, closeCart])

    const confirmFinalSuccess = useCallback(() => {
        clearCart()
        closeCart()
    }, [clearCart, closeCart])

    const getProductChanges = useCallback((item: OrderComparison['items'][0]): ProductChanges => ({
        isNew: item.originalAmount === 0 && item.currentAmount > 0,
        quantityChanged: item.originalAmount !== item.currentAmount,
        priceChanged: item.originalTotalPrice !== item.currentTotalPrice
    }), [])

    const resetState = useCallback(() => {
        setStage(0)
        setAvailablePromos([])
        setSelectedPromos([])
        setResult({ status: "idle" })
        setValidationError(null)
        setAppliedPromoResult(null)
    }, [])

    const getSavedMoney = useCallback((): number => {
        const savedMoney = appliedPromoResult!.order.oldTotal - appliedPromoResult!.order.newTotal
        return savedMoney > 0 ? savedMoney : 0
    }, [appliedPromoResult])

    useEffect(() => {
        if (result.status === "conflict") {
            const conflictResult = result as {
                status: "conflict";
                unavailable: { id: number; name: string; amount: number }[]
            }
            removeUnavailableItems(conflictResult.unavailable)
        }
    }, [result, removeUnavailableItems])

    return useMemo(() => ({
        stage,
        setStage,
        selectedPromos,
        availablePromos,
        result,
        validationError,
        appliedPromoResult,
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
        getSavedMoney,
        resetState
    }), [
        stage,
        selectedPromos,
        availablePromos,
        result,
        validationError,
        appliedPromoResult,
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
        getSavedMoney,
        resetState
    ])
}