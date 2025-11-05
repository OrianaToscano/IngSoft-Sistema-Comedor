import type React from "react"
import { useState } from "react"
import { useToast } from "@/hooks/use-toast"
import { useSignup } from "@/services/AuthServices"
import { UserCreateSchema } from "@/models/User"
import { ZodError } from "zod"
import { supabase } from "@/lib/supabase.ts"

export default function SignupForm() {
    const [form, setForm] = useState({
        username: "",
        password: "",
        name: "",
        surname: "",
        email: "",
        age: "",
        gender: "",
        address: "",
    })

    const [photoFile, setPhotoFile] = useState<File | null>(null)

    const { toast } = useToast()
    const signup = useSignup()

    const handleChange = (e: React.ChangeEvent<HTMLInputElement>) =>
        setForm({ ...form, [e.target.name]: e.target.value })

    const handlePhotoChange = (e: React.ChangeEvent<HTMLInputElement>) => {
        if (e.target.files && e.target.files[0]) {
            setPhotoFile(e.target.files[0])
        }
    }

    const uploadPhoto = async (file: File): Promise<string> => {
        const fileName = `${Date.now()}_${file.name}`

        const { error: uploadError } = await supabase.storage
            .from("user-photos")
            .upload(fileName, file)
        if (uploadError) throw uploadError

        const { data } = supabase.storage.from("user-photos").getPublicUrl(fileName)
        return data.publicUrl
    }

    const handleSubmit = async (e: React.FormEvent) => {
        e.preventDefault()
        try {
            let photoUrl: string | null = null
            if (photoFile) {
                photoUrl = await uploadPhoto(photoFile)
            }

            const parsed = UserCreateSchema.parse({
                ...form,
                age: Number(form.age),
                role: "ROLE_USER",
                photoUrl,
            })

            signup.mutate(parsed, {
                onSuccess: () => toast({ title: "Cuenta creada con éxito", duration: 2000 }),
                onError: (err) =>
                    toast({
                        variant: "destructive",
                        title: "Error al registrarse",
                        description: String(err),
                    }),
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
            <div className="bg-card border border-border rounded-lg shadow-sm w-full max-w-3xl p-8">
                <h1 className="text-3xl font-bold text-center mb-2">Crear cuenta</h1>
                <p className="text-muted-foreground text-center mb-8 text-sm">
                    Regístrate para acceder al comedor universitario
                </p>

                <form onSubmit={handleSubmit} className="grid grid-cols-1 md:grid-cols-2 gap-5">
                    <Input label="Nombre de usuario" name="username" value={form.username} onChange={handleChange} />
                    <Input label="Contraseña" name="password" type="password" value={form.password} onChange={handleChange} />
                    <Input label="Nombre" name="name" value={form.name} onChange={handleChange} />
                    <Input label="Apellido" name="surname" value={form.surname} onChange={handleChange} />
                    <Input label="Correo electrónico" name="email" type="email" value={form.email} onChange={handleChange} />
                    <Input label="Edad" name="age" type="number" value={form.age} onChange={handleChange} />
                    <Input label="Género" name="gender" value={form.gender} onChange={handleChange} />
                    <Input label="Dirección" name="address" value={form.address} onChange={handleChange} className="md:col-span-2" />

                    <div className="md:col-span-2">
                        <label className="block mb-2 text-sm font-medium text-foreground">Foto de perfil</label>
                        <input
                            type="file"
                            accept="image/*"
                            onChange={handlePhotoChange}
                            className="w-full"
                        />
                    </div>

                    <div className="md:col-span-2 pt-2">
                        <button
                            type="submit"
                            disabled={signup.isPending}
                            className="w-full py-3 rounded-md bg-primary text-primary-foreground hover:bg-primary/90 transition-colors font-medium disabled:opacity-50"
                        >
                            {signup.isPending ? "Creando cuenta..." : "Registrarse"}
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
                required={true}
                className="w-full px-3 py-2 rounded-md bg-background border border-input focus:border-ring focus:ring-1 focus:ring-ring outline-none transition-colors text-foreground"
            />
        </div>
    )
}
