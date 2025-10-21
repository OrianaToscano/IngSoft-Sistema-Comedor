import ForgotPasswordForm from "@/components/form-components/PasswordReset/ForgotPasswordForm.tsx";
import { CommonLayout } from "@/components/CommonLayout/CommonLayout.tsx";

export const ForgotPasswordScreen = () => {
    return (
        <CommonLayout>
            <ForgotPasswordForm />
        </CommonLayout>
    );
}
