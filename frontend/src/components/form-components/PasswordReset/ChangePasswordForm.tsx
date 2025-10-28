import { useState } from "react";
import { useToast } from "@/hooks/use-toast.ts";
import { ChangePasswordSchema, ChangePasswordInput } from "@/models/User.ts";
import { ZodError } from "zod";
import { Link } from "wouter";
import { useChangePassword } from "@/services/PasswordResetServices.ts";

export default function ChangePasswordForm() {
    const [form, setForm] = useState({ newPassword: "" });
    const { toast } = useToast();
    const changePassword = useChangePassword();

    const queryParams = new URLSearchParams(window.location.search);
    const token = queryParams.get("token") || "";

    console.log("Token:", token);

    const handleChange = (e: React.ChangeEvent<HTMLInputElement>) =>
        setForm({ ...form, [e.target.name]: e.target.value });

    const handleSubmit = (e: React.FormEvent) => {
        e.preventDefault();
        try {
            const payload: ChangePasswordInput = {
                token,
                newPassword: form.newPassword,
            };
            ChangePasswordSchema.parse(payload);

            changePassword.mutate(payload, {
                onSuccess: () =>
                    toast({
                        title: "Contraseña cambiada exitosamente",
                        duration: 2000,
                    }),
                onError: (err) =>
                    toast({
                        variant: "destructive",
                        title: "Error al cambiar contraseña",
                        description: String(err),
                    }),
            });

            setForm({ newPassword: "" });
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
                <h1 className="text-3xl font-bold text-center mb-2">Cambiar contraseña</h1>
                <p className="text-muted-foreground text-center mb-8 text-sm">Ingresa tu nueva contraseña</p>

                <form onSubmit={handleSubmit} className="space-y-5">
                    <Input
                        label="Nueva contraseña"
                        name="newPassword"
                        type="password"
                        placeholder="********"
                        value={form.newPassword}
                        onChange={handleChange}
                    />

                    <button
                        type="submit"
                        disabled={changePassword.isPending}
                        className="w-full py-3 rounded-md bg-primary text-primary-foreground hover:bg-primary/90 transition-colors font-medium disabled:opacity-50"
                    >
                        {changePassword.isPending ? "Guardando..." : "Cambiar contraseña"}
                    </button>

                    <div className="text-center pt-2">
                        <Link href="/login" className="text-sm text-primary hover:underline">
                            ← Volver al inicio de sesión
                        </Link>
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
