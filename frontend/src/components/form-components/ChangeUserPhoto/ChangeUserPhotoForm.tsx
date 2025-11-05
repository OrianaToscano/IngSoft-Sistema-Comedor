import type React from "react"
import { useState } from "react"
import { supabase } from "@/lib/supabase"
import { useUpdatePhoto } from "@/services/UserServices.ts";
import { UserPhotoUpdate, UserPhotoUpdateSchema } from "@/models/User.ts";
import {useFormToasts} from "@/hooks/use-form-toasts.ts";

export default function ChangeUserPhotoForm() {
    const [file, setFile] = useState<File | null>(null)
    const {showApiError, showSuccessToast, showSchemaError} = useFormToasts()
    const update = useUpdatePhoto()


    const buildSchema = (url: string): { data: UserPhotoUpdate | null, errorMessage: string | null } => {
        const payload = {newUrl: url}
        const result = UserPhotoUpdateSchema.safeParse(payload)
        if (result.success) {
            return {data: result.data, errorMessage: null}
        }
        const first = result.error.issues?.[0]
        return {data: null, errorMessage: first?.message ?? "Error de formato de datos"}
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

    const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
        if (e.target.files && e.target.files[0]) setFile(e.target.files[0])
    }

    const handleSubmit = async (e: React.FormEvent) => {
        e.preventDefault()
        const newUrl = await uploadPhoto(file!)

        const {data: data, errorMessage: schemaError} = buildSchema(newUrl)
        if (schemaError) {
            showSchemaError(schemaError)
            return
        }

        update.mutate({newUrl: data!}, {
            onSuccess: () => showSuccessToast("Foto actualizada correctamente"),
            onError: (err) => showApiError(err, "Error al actualizar la foto"),
        })
    }

    return (
        <form onSubmit={handleSubmit} className="grid grid-cols-1 gap-5">
            <div>
                <label className="block mb-2 text-sm font-medium text-foreground">
                    Nueva foto
                </label>
                <input
                    type="file"
                    accept="image/*"
                    onChange={handleFileChange}
                    required
                    className="w-full"
                />
            </div>

            <div className="pt-2">
                <button
                    type="submit"
                    disabled={update.isPending}
                    className="w-full py-3 rounded-md bg-primary text-primary-foreground hover:bg-primary/90 transition-colors font-medium disabled:opacity-50"
                >
                    {update.isPending ? "Subiendo..." : "Guardar foto"}
                </button>
            </div>
        </form>
    )
}
