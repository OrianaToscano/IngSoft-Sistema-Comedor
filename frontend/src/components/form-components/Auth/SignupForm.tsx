import type React from "react"
import { useState } from "react"
import { useSendVerificationEmail, useSignUpWithCode } from "@/services/AuthServices";
import { UserCreateSchema, UserCreate } from "@/models/User";
import { supabase } from "@/lib/supabase.ts"
import { useFormToasts } from "@/hooks/use-form-toasts.ts";
import { VerificationCodeModal } from "@/components/form-components/Auth/VerificationCodeModal";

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

    const [photoFile, setPhotoFile] = useState<File | null>(null);
    const [savedPayload, setSavedPayload] = useState<UserCreate | null>(null);
    const [isModalOpen, setModalOpen] = useState(false);
    const [modalError, setModalError] = useState<string | null>(null);

    const { showSchemaError, showApiError, showSuccessToast } = useFormToasts();
    const sendEmail = useSendVerificationEmail();
    const signupWithCode = useSignUpWithCode();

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

        let photoUrl: string | undefined
        if (photoFile) {
            photoUrl = await uploadPhoto(photoFile)
        }

        const data = {
            ...form,
            photoUrl,
            age: Number.parseInt(form.age),
        }

        const parsed = UserCreateSchema.safeParse(data);
        if (!parsed.success) {
            const msg = parsed.error.issues[0]?.message ?? "Datos invalidos";
            showSchemaError(msg);
            return;
        }

        setSavedPayload(parsed.data);

        sendEmail.mutate(
            { email: parsed.data.email },
            {
            onSuccess: () => {
                setModalOpen(true);
                showSuccessToast("Te enviamos un código a tu email");
            },
            onError: (err) => showApiError(err, "No se pudo enviar el ccódigo"),
        });
    }

    const handleVerify = (code: string) => {
        if (!savedPayload) return;

        signupWithCode.mutate(
            { ...savedPayload, code: code },
            {
                onSuccess: () => {
                    showSuccessToast("Cuenta creada correctamente");
                    setModalOpen(false);
                },
                onError: () =>
                    setModalError("Código incorrecto o vencido"),
            }
        )
    }

    const handleResend = () => {
        if (!savedPayload) return;
        sendEmail.mutate(
            { email: savedPayload.email },
            {
                onError: (err) => showApiError(err, "No se pudo reenviar el código"),
            }
        )
    }

    return (
        <>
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
                                disabled={sendEmail.isPending || signupWithCode.isPending}
                                className="w-full py-3 rounded-md bg-primary text-primary-foreground hover:bg-primary/90 transition-colors font-medium disabled:opacity-50"
                            >
                                {sendEmail.isPending ? "Enviando código..." : "Registrarse"}
                            </button>
                        </div>
                    </form>
                </div>
            </div>

            {isModalOpen && savedPayload && (
                <VerificationCodeModal
                    email={savedPayload.email}
                    onClose={() => setModalOpen(false)}
                    onSubmit={handleVerify}
                    onResend={handleResend}
                    errorMessage={modalError}
                    isLoading={signupWithCode.isPending}
                />
            )}
        </>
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
