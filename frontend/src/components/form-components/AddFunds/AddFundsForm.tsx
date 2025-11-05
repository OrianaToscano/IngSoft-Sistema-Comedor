import React, { useState } from "react"
import { useFormToasts } from "@/hooks/use-form-toasts.ts";
import { useUpdateCredit } from "@/services/UserServices.ts";
import { UserCreditUpdateSchema, UserCreditUpdate } from "@/models/User";

export default function AddFundsForm() {
    const [form, setForm] = useState({
        cardNumber: "",
        cardHolder: "",
        expiration: "",
        cvv: "",
        amount: "",
    })
    const {showApiError, showSuccessToast, showSchemaError} = useFormToasts()
    const update = useUpdateCredit()

    const handleChange = (e: React.ChangeEvent<HTMLInputElement>) =>
        setForm({ ...form, [e.target.name]: e.target.value })

    const buildSchema = (amount: number): { data: UserCreditUpdate | null, errorMessage: string | null } => {
        const payload = {addedCredit: amount}
        const result = UserCreditUpdateSchema.safeParse(payload)
        if (result.success) {
            return {data: result.data, errorMessage: null}
        }
        const first = result.error.issues?.[0]
        return {data: null, errorMessage: first?.message ?? "Error de formato de datos"}
    }

    const handleSubmit = (e: React.FormEvent) => {
        e.preventDefault()

        const {data: data, errorMessage: schemaError} = buildSchema(Number.parseFloat(form.amount))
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
                <h1 className="text-3xl font-bold text-center mb-2">
                    Cargar créditos
                </h1>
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
                    />
                    <Input
                        label="Titular"
                        name="cardHolder"
                        value={form.cardHolder}
                        onChange={handleChange}
                        className="md:col-span-2"
                    />
                    <Input
                        label="Vencimiento (MM/AA)"
                        name="expiration"
                        value={form.expiration}
                        onChange={handleChange}
                    />
                    <Input
                        label="CVV"
                        name="cvv"
                        type="password"
                        value={form.cvv}
                        onChange={handleChange}
                    />
                    <Input
                        label="Monto a cargar ($)"
                        name="amount"
                        type="number"
                        value={form.amount}
                        onChange={handleChange}
                        className="md:col-span-2"
                    />

                    <div className="md:col-span-2 pt-2">
                        <button
                            type="submit"
                            className="w-full py-3 rounded-md bg-primary text-primary-foreground hover:bg-primary/90 transition-colors font-medium"
                        >
                            Confirmar carga
                        </button>
                    </div>
                </form>
            </div>
        </div>
    )
}

function Input({
                   label,
                   name,
                   value,
                   onChange,
                   type = "text",
                   className = "",
               }: {
    label: string
    name: string
    value: string
    onChange: React.ChangeEventHandler<HTMLInputElement>
    type?: string
    className?: string
}) {
    return (
        <div className={className}>
            <label className="block mb-2 text-sm font-medium text-foreground">{label}</label>
            <input
                name={name}
                type={type}
                value={value}
                onChange={onChange}
                required
                className="w-full px-3 py-2 rounded-md bg-background border border-input focus:border-ring focus:ring-1 focus:ring-ring outline-none transition-colors text-foreground"
            />
        </div>
    )
}
