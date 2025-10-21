import {useMutation, useQueryClient} from "@tanstack/react-query";
import { BASE_API_URL } from "@/config/app-query-client";
import {
    ForgotPasswordInput,
    ForgotPasswordSchema,
    ChangePasswordInput,
    ChangePasswordSchema
} from "@/models/User";
import {fetchApi} from "@/lib/api";

const ENDPOINT_URL: string = `${BASE_API_URL}/password-resets`;

export const useRequestPasswordReset = () => {
    const qc = useQueryClient();

    return useMutation({
        mutationFn: async (input: ForgotPasswordInput) => {
            const email = ForgotPasswordSchema.parse(input);

            const options = {
                method: "POST",
                headers: { "Content-Type": "application/json", },
                body: JSON.stringify(email),
            };

            return fetchApi(ENDPOINT_URL, options);
        }, onSuccess: () => qc.invalidateQueries({ queryKey: ["password-resets"] })
    });
}

export const useChangePassword = () => {
    const qc = useQueryClient();

    return useMutation({
        mutationFn: async (input: ChangePasswordInput) => {
            const payload = ChangePasswordSchema.parse(input);

            const options = {
                method: "PATCH",
                headers: { "Content-Type": "application/json", },
                body: JSON.stringify(payload),
            };

            return fetchApi(ENDPOINT_URL, options);
        }, onSuccess: () => qc.invalidateQueries({ queryKey: ["password-resets"] })
    });
}