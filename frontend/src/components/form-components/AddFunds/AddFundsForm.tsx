import React, { useState } from "react"
import { z } from "zod"
import { useFormToasts } from "@/hooks/use-form-toasts.ts"
import { useUpdateCredit } from "@/services/UserServices.ts"
import { UserCreditUpdateSchema, UserCreditUpdate } from "@/models/User";

export const CreditCardFrontValidationSchema = z.object({
    cardNumber: z
        .string()
        .regex(/^\d{13,19}$/, "El número de tarjeta debe tener entre 13 y 19 dígitos"),
    cardHolder: z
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

export default function AddFundsForm() {
    const [form, setForm] = useState({
        cardNumber: "",
        cardHolder: "",
        expiration: "",
        cvv: "",
        amount: "",
    })
    const { showApiError, showSuccessToast, showSchemaError } = useFormToasts()
    const update = useUpdateCredit()

    const [errors, setErrors] = useState<Record<string, string>>({})

    const handleChange = (field: keyof typeof form, value: string) => {
        setForm((prev) => ({ ...prev, [field]: value }))

        const fieldSchema = CreditCardFrontValidationSchema.shape[field]
        const result = fieldSchema.safeParse(value)

        if (result.success) {
            setErrors((prev) => ({ ...prev, [field]: "" }))
        } else {
            const message = result.error.issues?.[0]?.message || "Valor inválido"
            setErrors((prev) => ({ ...prev, [field]: message }))
        }
    }

    const buildSchema = (fields: typeof form): { data: UserCreditUpdate | null, errorMessage: string | null } => {
        const cardResult = CreditCardFrontValidationSchema.safeParse(fields)
        if (!cardResult.success) {
            const first = cardResult.error.issues?.[0]
            return { data: null, errorMessage: first?.message ?? "Error en los datos de la tarjeta" }
        }

        const amount = Number.parseFloat(form.amount)
        const payload = { addedCredit: amount }
        const result = UserCreditUpdateSchema.safeParse(payload)
        if (!result.success) {
            const first = result.error.issues?.[0]
            return { data: null, errorMessage: first?.message ?? "Error de formato en el monto" }
        }

        return { data: result.data, errorMessage: null }
    }

    const handleSubmit = (e: React.FormEvent) => {
        e.preventDefault()

        const {data: data, errorMessage: schemaError} = buildSchema(form)
        if (schemaError) {
            showSchemaError(schemaError)
            return
        }

        update.mutate({addedCredit: data!}, {
            onSuccess: () => showSuccessToast("Monto acreditado correctamente", `Se sumaron ${form.amount} creditos a tu cuenta`),
            onError: (err) => showApiError(err, "No se pudo acreditar el dinero")
        })
    }

    return (
        <div className="flex items-center justify-center min-h-[calc(100vh-16rem)] py-8 px-4">
            <div className="bg-card border border-border rounded-lg shadow-sm w-full max-w-2xl p-8">
                <h1 className="text-3xl font-bold text-center mb-2">Cargar créditos</h1>
                <p className="text-muted-foreground text-center mb-8 text-sm">
                    Ingresá los datos de tu tarjeta y el monto que querés cargar en tu cuenta del comedor
                </p>

                <form onSubmit={handleSubmit} className="grid grid-cols-1 md:grid-cols-2 gap-5">
                    <Input
                        label="Número de tarjeta"
                        name="cardNumber"
                        value={form.cardNumber}
                        onChange={handleChange}
                        className="md:col-span-2"
                        error={errors.cardNumber}
                    />
                    <Input
                        label="Titular"
                        name="cardHolder"
                        value={form.cardHolder}
                        onChange={handleChange}
                        className="md:col-span-2"
                        error={errors.cardHolder}
                    />
                    <Input
                        label="Vencimiento (MM/AA)"
                        name="expiration"
                        value={form.expiration}
                        onChange={handleChange}
                        error={errors.expiration}
                    />
                    <Input
                        label="CVV"
                        name="cvv"
                        type="password"
                        value={form.cvv}
                        onChange={handleChange}
                        error={errors.cvv}
                    />
                    <Input
                        label="Monto a cargar ($)"
                        name="amount"
                        type="number"
                        value={form.amount}
                        onChange={handleChange}
                        className="md:col-span-2"
                        error={errors.amount}
                    />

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

function Input({ label, name, value, onChange, type = "text", className = "", error }: any) {
    return (
        <div className={className}>
            <label className="block mb-2 text-sm font-medium text-foreground">{label}</label>
            <input
                name={name}
                type={type}
                value={value}
                onChange={(e) => onChange(name, e.target.value)}
                required
                className="w-full px-3 py-2 rounded-md bg-background border border-input focus:border-ring focus:ring-1 focus:ring-ring outline-none transition-colors text-foreground"
            />
            {error && <div className="mt-1 text-sm text-destructive">{error}</div>}
        </div>
    )
}
