import React, { useState } from "react"
import { z } from "zod"
import { useFormToasts } from "@/hooks/use-form-toasts.ts"
import { useUpdateCredit } from "@/services/UserServices.ts"
import { UserCreditUpdateSchema, UserCreditUpdate } from "@/models/User";

interface CreditCard {
    number: string
    holder: string
    expiration: string
    cvv: string
    amount: string
}

export const CreditCardFrontValidationSchema = z.object({
    number: z
        .string()
        .regex(/^\d{13,19}$/, "El número de tarjeta debe tener entre 13 y 19 dígitos"),
    holder: z
        .string()
        .min(1, "El nombre del titular es obligatorio")
        .regex(/^[a-zA-ZÀ-ÿ\s]+$/, "El nombre del titular solo puede contener letras"),
    expiration: z
        .string()
        .regex(/^(0[1-9]|1[0-2])\/(\d{2})$/, "Formato inválido (MM/AA)")
        .refine((val) => validateExpiration(val), "Tarjeta vencida"),
    cvv: z.string().regex(/^\d{3,4}$/, "El CVV debe tener 3 o 4 dígitos"),
    amount: z
        .string()
        .refine((val) => Number(val) > 0, "El monto debe ser mayor a 0"),
})

function validateExpiration(exp: string) {
    const [monthStr, yearStr] = exp.split("/")
    const month = parseInt(monthStr, 10)
    const year = 2000 + parseInt(yearStr, 10)
    const now = new Date()
    const expDate = new Date(year, month)
    return expDate > now
}

const validateBusinessRules = (card: CreditCard): string | null => {
    const quantity = Number(card.amount);
    if (isNaN(quantity) || quantity <= 0) {
        return `El crédito a depositar debe ser un número válido`
    }
    if (card.number.length < 13 || card.number.length > 19) {
        return "El número de tarjeta debe tener entre 13 y 19 dígitos"
    }
    if (!/^\d+$/.test(card.number)) {
        return "El número de tarjeta solo puede contener dígitos"
    }
    if (card.holder.trim() === "") {
        return "El nombre del titular es obligatorio"
    }
    if (!/^[a-zA-ZÀ-ÿ\s]+$/.test(card.holder)) {
        return "El nombre del titular solo puede contener letras"
    }
    if (!/^(0[1-9]|1[0-2])\/(\d{2})$/.test(card.expiration)) {
        return "Formato de vencimiento inválido (MM/AA)"
    }
    if (!validateExpiration(card.expiration)) {
        return "La tarjeta está vencida"
    }
    if (!/^\d{3,4}$/.test(card.cvv)) {
        return "El CVV debe tener 3 o 4 dígitos"
    }
    return null
}

const buildSchema = (card: CreditCard): { data: UserCreditUpdate | null, errorMessage: string | null } => {
    const cardResult = CreditCardFrontValidationSchema.safeParse(card)
    if (!cardResult.success) {
        const first = cardResult.error.issues?.[0]
        return { data: null, errorMessage: first?.message ?? "Error en los datos de la tarjeta" }
    }
    const payload = { addedCredit: Number(card.amount) }

    const amountResult = UserCreditUpdateSchema.safeParse(payload)
    return { data: amountResult.data!, errorMessage: null }
}

export default function AddFundsForm() {
    const [cardNumber, setCardNumber] = useState("")
    const [cardHolder, setCardHolder] = useState("")
    const [cardExpiration, setExpiration] = useState("")
    const [cardCvv, setCvv] = useState("")
    const [amount, setAmount] = useState("")

    const { showApiError, showSuccessToast, showSchemaError, showBusinessError } = useFormToasts()
    const update = useUpdateCredit()

    const resetForm = () => {
        setCardNumber("")
        setCardHolder("")
        setExpiration("")
        setCvv("")
        setAmount("")
    }

    const handleSubmit = (e: React.FormEvent) => {
        e.preventDefault()

        const creditCard: CreditCard = {
            number: cardNumber,
            holder: cardHolder,
            expiration: cardExpiration,
            cvv: cardCvv,
            amount: amount
        }

        const businessError = validateBusinessRules(creditCard)
        if (businessError) {
            showBusinessError(businessError)
            return
        }

        const { data, errorMessage: schemaError } = buildSchema(creditCard)
        if (schemaError) {
            showSchemaError(schemaError)
            return
        }

        update.mutate({ addedCredit: data! }, {
            onSuccess: () => {
                showSuccessToast("Monto acreditado correctamente", `Se sumaron ${amount} creditos a tu cuenta`)
                resetForm()
            },
            onError: (err) => showApiError(err, "No se pudo acreditar el dinero")
        })
    }

    const formatExpiration = (value: string) => {
        const cleanValue = value.replace(/\D/g, '');
        if (cleanValue.length <= 2) {
            return cleanValue;
        } else {
            return `${cleanValue.slice(0, 2)}/${cleanValue.slice(2, 4)}`;
        }
    }

    return (
        <div className="flex items-center justify-center min-h-[calc(100vh-16rem)] py-8 px-4">
            <div className="bg-card border border-border rounded-lg shadow-sm w-full max-w-2xl p-8">
                <h1 className="text-3xl font-bold text-center mb-2">Cargar créditos</h1>
                <p className="text-muted-foreground text-center mb-8 text-sm">
                    Ingresá los datos de tu tarjeta y el monto que querés cargar en tu cuenta del comedor
                </p>

                <form onSubmit={handleSubmit} className="grid grid-cols-1 md:grid-cols-2 gap-5">
                    <div className="md:col-span-2 ">
                        <label className="block mb-2 text-sm font-medium text-foreground">Número de tarjeta</label>
                        <input
                            id="number"
                            name="cardNumber"
                            type="text"
                            inputMode="numeric"
                            value={cardNumber}
                            onChange={(e) => setCardNumber(e.target.value.replace(/\D/g, ''))}
                            className="w-full px-3 py-2 rounded-md bg-background border border-input focus:border-ring focus:ring-1 focus:ring-ring outline-none transition-colors text-foreground"
                            placeholder="1234567890123456"
                            maxLength={19}
                        />
                    </div>

                    <div className="md:col-span-2">
                        <label className="block mb-2 text-sm font-medium text-foreground">Titular</label>
                        <input
                            id="holder"
                            name="cardHolder"
                            type="text"
                            value={cardHolder}
                            onChange={(e) => setCardHolder(e.target.value)}
                            className="w-full px-3 py-2 rounded-md bg-background border border-input focus:border-ring focus:ring-1 focus:ring-ring outline-none transition-colors text-foreground"
                            placeholder="JUAN PEREZ"
                        />
                    </div>

                    <div>
                        <label className="block mb-2 text-sm font-medium text-foreground">Vencimiento (MM/AA)</label>
                        <input
                            id="expiration"
                            name="expiration"
                            type="text"
                            value={cardExpiration}
                            onChange={(e) => setExpiration(formatExpiration(e.target.value))}
                            className="w-full px-3 py-2 rounded-md bg-background border border-input focus:border-ring focus:ring-1 focus:ring-ring outline-none transition-colors text-foreground"
                            placeholder="MM/AA"
                            maxLength={5}
                        />
                    </div>

                    <div>
                        <label className="block mb-2 text-sm font-medium text-foreground">CVV</label>
                        <input
                            id="cvv"
                            name="cvv"
                            type="password"
                            inputMode="numeric"
                            value={cardCvv}
                            onChange={(e) => setCvv(e.target.value.replace(/\D/g, ''))}
                            className="w-full px-3 py-2 rounded-md bg-background border border-input focus:border-ring focus:ring-1 focus:ring-ring outline-none transition-colors text-foreground"
                            placeholder="123"
                            maxLength={4}
                        />
                    </div>

                    <div className="md:col-span-2">
                        <label className="block mb-2 text-sm font-medium text-foreground">Monto a cargar ($)</label>
                        <input
                            id="amount"
                            name="amount"
                            type="number"
                            value={amount}
                            onChange={(e) => setAmount(e.target.value)}
                            className="w-full px-3 py-2 rounded-md bg-background border border-input focus:border-ring focus:ring-1 focus:ring-ring outline-none transition-colors text-foreground"
                            placeholder="0.00"
                            min="0"
                            step="0.01"
                        />
                    </div>

                    <div className="md:col-span-2 pt-2">
                        <button
                            type="submit"
                            disabled={update.isPending}
                            className="w-full py-3 rounded-md bg-primary text-primary-foreground hover:bg-primary/90 transition-colors font-medium disabled:opacity-50"
                        >
                            {update.isPending ? "Procesando..." : "Confirmar carga"}
                        </button>
                    </div>
                </form>
            </div>
        </div>
    )
}