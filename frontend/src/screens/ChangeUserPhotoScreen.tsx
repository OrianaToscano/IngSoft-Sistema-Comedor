import ChangeProfilePhotoForm from "@/components/form-components/ChangeUserPhoto/ChangeUserPhotoForm.tsx"
import {CommonLayout} from "@/components/CommonLayout/CommonLayout.tsx";

export default function ChangeUserPhotoScreen() {
    return (
        <CommonLayout>
            <div className="flex items-center justify-center min-h-[calc(100vh-16rem)] py-8 px-4">
                <div className="bg-card border border-border rounded-lg shadow-sm w-full max-w-2xl p-8">
                    <h1 className="text-3xl font-bold text-center mb-2">Cambiar foto de perfil</h1>

                    <p className="text-muted-foreground text-center mb-8 text-sm">
                        Subí una nueva imagen para tu perfil
                    </p>

                    <ChangeProfilePhotoForm />
                </div>
            </div>
        </CommonLayout>

    )
}