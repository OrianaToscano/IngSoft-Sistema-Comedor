import { useState } from "react";
import { useToast } from "@/hooks/use-toast.ts";
import { ForgotPasswordSchema } from "@/models/User.ts";
import { ZodError } from "zod";
import { Link } from "wouter";
import { useRequestPasswordReset } from "@/services/PasswordResetServices.ts";

export default function ForgotPasswordForm() {
    const [form, setForm] = useState({ email: "" });
    const { toast } = useToast();

    const handleChange = (e: React.ChangeEvent<HTMLInputElement>) =>
        setForm({ ...form, [e.target.name]: e.target.value });

    const request = useRequestPasswordReset();

    const handleSubmit = async (e: React.FormEvent) => {
        e.preventDefault();
        try {
            const parsed = ForgotPasswordSchema.parse(form);

            request.mutate(parsed, {
                onSuccess: () =>
                    toast({ title: "Envío de email exitoso", duration: 2000 }),
                onError: (err) =>
                    toast({
                        variant: "destructive",
                        title: "Error al enviar email",
                        description: String(err),
                    }),
            });

            setForm({ email: "" });
        } catch (err) {
            if (err instanceof ZodError) {
                toast({
                    variant: "destructive",
                    title: "Error de validación",
                    description: err.issues[0]?.message,
                });
            }
        }
    };

    return (
        <div className="flex items-center justify-center min-h-[calc(100vh-16rem)] py-8 px-4">
            <div className="bg-card border border-border rounded-lg shadow-sm w-full max-w-md p-8">
                <h1 className="text-3xl font-bold text-center mb-2">Recuperar contraseña</h1>
                <p className="text-muted-foreground text-center mb-8 text-sm">
                    Te enviaremos un enlace para restablecer tu contraseña
                </p>

                <form onSubmit={handleSubmit} className="space-y-5">
                    <Input
                        label="Correo electrónico"
                        name="email"
                        type="email"
                        placeholder="tuemail@ejemplo.com"
                        value={form.email}
                        onChange={handleChange}
                    />

                    <button
                        type="submit"
                        disabled={request.isPending}
                        className="w-full py-3 rounded-md bg-primary text-primary-foreground hover:bg-primary/90 transition-colors font-medium disabled:opacity-50"
                    >
                        {request.isPending ? "Enviando..." : "Enviar enlace de recuperación"}
                    </button>

                    <div className="text-center">
                        <Link
                            href="/login"
                            className="text-sm text-primary hover:underline"
                        >
                            ← Volver al inicio de sesión
                        </Link>
                    </div>
                </form>
            </div>
        </div>
    );
}

function Input({
                   label,
                   name,
                   value,
                   placeholder,
                   type = "text",
                   onChange,
               }: {
    label: string;
    name: string;
    value: string;
    placeholder?: string;
    type?: string;
    onChange: React.ChangeEventHandler<HTMLInputElement>;
}) {
    return (
        <div>
            <label className="block mb-2 text-sm font-medium text-foreground">{label}</label>
            <input
                name={name}
                type={type}
                value={value}
                onChange={onChange}
                placeholder={placeholder}
                required
                className="w-full px-3 py-2 rounded-md bg-background border border-input focus:border-ring focus:ring-1 focus:ring-ring outline-none transition-colors text-foreground"
            />
        </div>
    );
}