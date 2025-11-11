import { useMutation, useQueryClient } from "@tanstack/react-query";
import { ForgotPasswordInput, ForgotPasswordSchema, ChangePasswordInput, ChangePasswordSchema,} from "@/models/User";
import { ApiService } from "@/services/ApiServices";

const ENDPOINT = "/password-resets";

export const useRequestPasswordReset = () => {
    const qc = useQueryClient();

    return useMutation({
        mutationFn: async (input: ForgotPasswordInput) => {
            const payload = ForgotPasswordSchema.parse(input);
            return ApiService.post(ENDPOINT, payload);
        },
        onSuccess: () => qc.invalidateQueries({ queryKey: ["password-resets"] }),
    });
};

export const useChangePassword = () => {
    const qc = useQueryClient();

    return useMutation({
        mutationFn: async (input: ChangePasswordInput) => {
            const payload = ChangePasswordSchema.parse(input);
            return ApiService.patch(ENDPOINT, payload);
        },
        onSuccess: () => qc.invalidateQueries({ queryKey: ["password-resets"] }),
    });
};
