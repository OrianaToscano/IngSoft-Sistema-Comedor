import { useMutation, useQueryClient } from "@tanstack/react-query";
import { AuthResponse, AuthResponseSchema, LoginRequest, UserCreate, UserCreateSchema, EmailSchema, VerifiedUserCreate, VerifiedUserCreateSchema, Email } from "@/models/User";
import { useToken } from "@/contexts/TokenContext.tsx";
import { ApiService } from "@/services/ApiServices";

export function useLogin() {
    const [, setToken] = useToken();
    const qc = useQueryClient();

    return useMutation({
        mutationFn: async (req: LoginRequest) => {
            const tokens = await auth("POST", "/sessions", req);
            setToken({ state: "LOGGED_IN", tokens });
        },
        onSuccess: async () => {
            await qc.resetQueries();
        },
    });
}

export function useRefresh() {
    const [tokenState, setToken] = useToken();

    return useMutation({
        mutationFn: async () => {
            if (tokenState.state !== "LOGGED_IN") {
                throw new Error("Cannot refresh without being logged in");
            }

            const refreshToken = tokenState.tokens.refreshToken;
            const tokenPromise = auth("PUT", "/sessions", { refreshToken });

            setToken({ state: "REFRESHING", tokenPromise });

            try {
                const newTokens = await tokenPromise;
                setToken({ state: "LOGGED_IN", tokens: newTokens });
                return newTokens;
            } catch (err) {
                setToken({ state: "LOGGED_OUT" });
                throw err;
            }
        },
    });
}

async function auth(method: "PUT" | "POST", endpoint: string, data: object): Promise<AuthResponse> {
    const response = await ApiService.request<AuthResponse>(endpoint, {method, body: JSON.stringify(data),});
    return AuthResponseSchema.parse(response);
}

export function useSignup() {
    const [, setToken] = useToken();
    const qc = useQueryClient();

    return useMutation({
        mutationFn: async (req: UserCreate) => {
            const parsed = UserCreateSchema.parse(req);
            const tokens = await auth("POST", "/users", parsed);
            setToken({ state: "LOGGED_IN", tokens });
        },
        onSuccess: async () => {
            await qc.resetQueries();
        },
    });
}

export function useSendVerificationEmail() {
    return useMutation({
        mutationFn: async (req: Email) => {
            const parsed = EmailSchema.parse(req);
            await ApiService.request<AuthResponse>("/users/verification-requests", {method: "POST", body: JSON.stringify(parsed),});
        },
    });
}

export function useSignUpWithCode() {
    const [, setToken] = useToken();
    const qc = useQueryClient();

    return useMutation({
        mutationFn: async (req: VerifiedUserCreate) => {
            const parsed = VerifiedUserCreateSchema.parse(req);
            const tokens = await auth("POST", "/users/v2", parsed);
            setToken({ state: "LOGGED_IN", tokens });
        },
        onSuccess: async () => qc.resetQueries(),
    });
}