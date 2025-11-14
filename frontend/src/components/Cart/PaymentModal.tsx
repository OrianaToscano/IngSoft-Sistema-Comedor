import React, { useEffect } from "react"
import { createPortal } from "react-dom"
import { motion } from "framer-motion"
import { PaymentMethod } from "@/config/constants/payment-methods"
import { usePaymentFlow } from "@/hooks/use-payment-flow.ts"
import { usePaymentStages } from "@/components/Cart/PaymentStages.tsx"

type Props = {
    isOpen: boolean
    onClose: () => void
    paymentMethod: PaymentMethod
}

export const PaymentModal: React.FC<Props> = ({ isOpen, onClose, paymentMethod }) => {
    const checkout = usePaymentFlow(paymentMethod)

    const stages = usePaymentStages({ checkout, paymentMethod, onClose })
    const slides = 4
    const translateX = `-${checkout.stage * (100 / slides)}%`

    useEffect(() => {
        if (isOpen) {
            checkout.loadValidPromotions()
        } else {
            checkout.resetState()
        }
    }, [checkout, isOpen])

    useEffect(() => {
        if (checkout.result.status === "success") {
            checkout.confirmFinalSuccess()
        }
    }, [checkout, checkout.result.status])

    if (!isOpen) return null
    if (typeof document === "undefined") return null

    return createPortal(
        <div className="fixed inset-0 z-[200]">
            <div className="absolute inset-0 bg-black/60" />
            <div className="fixed inset-0 flex items-center justify-center p-10 pointer-events-none">
                <div className="w-full max-w-6xl h-[86vh] bg-card border border-border rounded-lg overflow-hidden relative px-20 py-12 pointer-events-auto">
                    {stages.renderProgressIndicator()}
                    <div className="h-[calc(100%-10rem)] overflow-hidden">
                        <motion.div
                            animate={{ x: translateX }}
                            transition={{ type: "spring", stiffness: 200, damping: 30 }}
                            className="flex h-full"
                            style={{ width: `${slides * 100}%` }}
                        >
                            {stages.renderStage0()}
                            {stages.renderStage1()}
                            {stages.renderStage2()}
                            {stages.renderStage3()}
                        </motion.div>
                    </div>
                    {stages.renderNavigation()}
                </div>
            </div>
        </div>,
        document.body,
    )
}

export default PaymentModal