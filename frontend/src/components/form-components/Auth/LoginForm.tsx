"use client"

import type React from "react"

import { useState } from "react"
import { useToast, BackendError } from "@/hooks/use-toast"
import { useLogin } from "@/services/AuthServices"
import { LoginSchema } from "@/models/User"
import { ZodError } from "zod"
import { Link } from "wouter"
import { getErrorMessage } from "@/config/constants/error-map.ts";

export default function LoginForm() {
    const [form, setForm] = useState({ username: "", password: "" })
    const { toast } = useToast()
    const login = useLogin()

    const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => setForm({ ...form, [e.target.name]: e.target.value })

    const handleSubmit = (e: React.FormEvent) => {
        e.preventDefault()
        try {
            const parsed = LoginSchema.parse(form)
            login.mutate(parsed, {
                onSuccess: () => toast({ title: "Inicio de sesión exitoso", duration: 2000 }),
                onError: (err: BackendError) => {
                    const backendMessage = err?.response?.data?.message || err?.message
                    toast({
                        variant: "destructive",
                        title: "Error al iniciar sesión",
                        description: getErrorMessage(backendMessage),
                    })
                },
            })
        } catch (err) {
            if (err instanceof ZodError) {
                toast({
                    variant: "destructive",
                    title: "Error de validación",
                    description: err.issues[0]?.message,
                })
            }
        }
    }

    return (
        <div className="flex items-center justify-center min-h-[calc(100vh-16rem)] py-8 px-4">
            <div className="bg-card border border-border rounded-lg shadow-sm w-full max-w-md p-8">
                <h1 className="text-3xl font-bold text-center mb-2">Iniciar sesión</h1>
                <p className="text-muted-foreground text-center mb-8 text-sm">Accede a tu cuenta del comedor</p>

                <form onSubmit={handleSubmit} className="space-y-5">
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
                        disabled={login.isPending}
                        className="w-full py-3 rounded-md bg-primary text-primary-foreground hover:bg-primary/90 transition-colors font-medium disabled:opacity-50"
                    >
                        {login.isPending ? "Ingresando..." : "Entrar"}
                    </button>

                    <div className="text-center pt-2">
                        <Link href="/olvide-mi-contraseña" className="text-sm text-primary hover:underline">
                            ¿Olvidaste tu contraseña?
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
    label: string
    name: string
    value: string
    placeholder?: string
    type?: string
    onChange: React.ChangeEventHandler<HTMLInputElement>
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
                className="w-full px-3 py-2 rounded-md bg-background border border-input focus:border-ring focus:ring-1 focus:ring-ring outline-none transition-colors text-foreground"
            />
        </div>
    )
}
