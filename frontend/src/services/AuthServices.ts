import {useMutation, useQueryClient} from "@tanstack/react-query";

import { BASE_API_URL } from "@/config/app-query-client";
import { AuthResponseSchema, LoginRequest } from "@/models/User";
import { useToken } from "../contexts/TokenContext.tsx";
import { UserCreateSchema, UserCreate} from "@/models/User";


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
        }
    });
}

export function useRefresh() {
    const [tokenState, setToken] = useToken();

    return useMutation({
        mutationFn: async () => {
            if (tokenState.state !== "LOGGED_IN") {
                return;
            }

            try {
                const refreshToken = tokenState.tokens.refreshToken;
                const tokenPromise = auth("PUT", "/sessions", { refreshToken });
                setToken({ state: "REFRESHING", tokenPromise });
                setToken({ state: "LOGGED_IN", tokens: await tokenPromise });
            } catch (err) {
                setToken({ state: "LOGGED_OUT" });
                throw err;
            }
        },
    });
}
async function auth(method: "PUT" | "POST", endpoint: string, data: object) {
    const response = await fetch(BASE_API_URL + endpoint, {
        method,
        headers: {
            Accept: "application/json",
            "Content-Type": "application/json",
        },
        body: JSON.stringify(data),
    });

    if (response.ok) {
        return AuthResponseSchema.parse(await response.json());
    } else {
        throw new Error(`Failed with status ${response.status}: ${await response.text()}`);
    }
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
        }
    });
}

