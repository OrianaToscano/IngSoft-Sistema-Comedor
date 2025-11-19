import React, {useEffect, useRef} from "react"
import { createPortal } from "react-dom"
import { motion } from "framer-motion"
import { PaymentMethod } from "@/config/constants/payment-methods"
import { usePaymentFlow } from "@/hooks/use-payment-flow.ts"
import { usePaymentStages } from "@/components/Cart/PaymentStages.tsx"

type PaymentModalProps = {
    isOpen: boolean
    onClose: () => void
    paymentMethod: PaymentMethod
}

export const PaymentModal: React.FC<PaymentModalProps> = ({isOpen, onClose, paymentMethod}) => {
    const checkout = usePaymentFlow(paymentMethod)
    const isLoadingRef = useRef(false)
    const hasAttemptedLoadRef = useRef(false)

    const stages = usePaymentStages({ checkout, paymentMethod, onClose })
    const slides = 4
    const translateX = `-${checkout.stage * (100 / slides)}%`

    useEffect(() => {
        if (isOpen && !isLoadingRef.current && !hasAttemptedLoadRef.current) {
            isLoadingRef.current = true
            hasAttemptedLoadRef.current = true

            checkout.loadValidPromotions().finally(() => {
                isLoadingRef.current = false
            })
        }
    },)

    useEffect(() => {
        if (!isOpen) {
            hasAttemptedLoadRef.current = false
            checkout.resetState()
        }
    },)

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