import { useState } from "react";
import { useToast } from "@/hooks/use-toast";
import { useLogin } from "@/services/AuthServices";
import { LoginSchema } from "@/models/User";
import { ZodError } from "zod";
import { Link } from "wouter";

export default function LoginForm() {
    const [form, setForm] = useState({ username: "", password: "" });
    const { toast } = useToast();
    const login = useLogin();

    const handleChange = (e: React.ChangeEvent<HTMLInputElement>) =>
        setForm({ ...form, [e.target.name]: e.target.value });

    const handleSubmit = (e: React.FormEvent) => {
        e.preventDefault();
        try {
            const parsed = LoginSchema.parse(form);
            login.mutate(parsed, {
                onSuccess: () =>
                    toast({ title: "Inicio de sesión exitoso", duration: 2000 }),
                onError: (err) =>
                    toast({
                        variant: "destructive",
                        title: "Error al iniciar sesión",
                        description: String(err),
                    }),
            });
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
        <div className="flex items-center justify-center min-h-screen bg-neutral-950 text-white">
            <div className="bg-neutral-900 p-10 rounded-2xl shadow-xl w-full max-w-md">
                <h1 className="text-3xl font-semibold text-center mb-8">Iniciar sesión</h1>

                <form onSubmit={handleSubmit} className="space-y-6">
                    <Input
                        label="Nombre de usuario"
                        name="username"
                        placeholder="Ej: juanperez"
                        value={form.username}
                        onChange={handleChange}
                    />
                    <Input
                        label="Contraseña"
                        name="password"
                        type="password"
                        placeholder="********"
                        value={form.password}
                        onChange={handleChange}
                    />

                    <button
                        type="submit"
                        className="w-full py-3 rounded-md bg-primary text-primary-foreground hover:bg-primary/90 transition-colors"
                    >
                        {login.isPending ? "Ingresando..." : "Entrar"}
                    </button>

                    <div className="text-center">
                        <Link
                            href="/olvide-mi-contraseña"
                            className="text-sm text-primary hover:underline"
                        >
                            ¿Olvidaste tu contraseña?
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
            <label className="block mb-2 text-sm font-medium">{label}</label>
            <input
                name={name}
                type={type}
                value={value}
                onChange={onChange}
                placeholder={placeholder}
                className="w-full px-3 py-2 rounded-md bg-neutral-800 border border-neutral-700 focus:border-green-500 outline-none transition-colors"
            />
        </div>
    );
}