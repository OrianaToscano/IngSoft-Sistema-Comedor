import React from "react"
import { PaymentMethod, PaymentMethodLabels } from "@/config/constants/payment-methods.ts"

type PaymentSelectorProps = {
    value: PaymentMethod | null
    onChange: (v: PaymentMethod | null) => void
    required?: boolean
}

export const PaymentSelector: React.FC<PaymentSelectorProps> = ({ value, onChange, required = false }) => {
    return (
        <div>
            <label className="block mb-2 text-sm font-medium text-foreground">Medio de pago</label>
            <select
                value={value ?? ""}
                onChange={(e) => onChange(e.target.value ? (e.target.value as PaymentMethod) : null)}
                className="w-full px-3 py-2 rounded-md bg-background border border-input focus:border-ring focus:ring-1 focus:ring-ring outline-none transition-colors text-foreground"
                aria-required={required}
            >
                <option value="">{required ? "Seleccione un medio de pago" : "Sin seleccion"}</option>
                {Object.values(PaymentMethod).map((pm) => (
                    <option key={pm} value={pm}>
                        {PaymentMethodLabels[pm]}
                    </option>
                ))}
            </select>
        </div>
    )
}

export default PaymentSelector
