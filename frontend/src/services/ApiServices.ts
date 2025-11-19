import { BASE_API_URL } from "@/config/app-query-client";
import { fetchApi } from "@/lib/api";

export class ApiService {
    private static jsonHeaders = {
        Accept: "application/json",
        "Content-Type": "application/json",
    };

    static async request<T = unknown>(
        endpoint: string,
        options: RequestInit = {}
    ): Promise<T> {
        const url = `${BASE_API_URL}${endpoint}`;
        return fetchApi(url, {
            ...options,
            headers: {
                ...this.jsonHeaders,
                ...options.headers,
            },
        });
    }

    static async authenticatedRequest<T = unknown>(
        getAccessToken: () => Promise<string>,
        endpoint: string,
        options: RequestInit = {}
    ): Promise<T> {
        const token = await getAccessToken();
        return this.request<T>(endpoint, {
            ...options,
            headers: {
                ...options.headers,
                Authorization: `Bearer ${token}`,
            },
        });
    }

    static get<T = unknown>(endpoint: string) {
        return this.request<T>(endpoint, { method: "GET" });
    }

    static post<T = unknown>(endpoint: string, data?: unknown) {
        return this.request<T>(endpoint, {
            method: "POST",
            body: data ? JSON.stringify(data) : undefined,
        });
    }

    static put<T = unknown>(endpoint: string, data?: unknown) {
        return this.request<T>(endpoint, {
            method: "PUT",
            body: data ? JSON.stringify(data) : undefined,
        });
    }

    static patch<T = unknown>(endpoint: string, data?: unknown) {
        return this.request<T>(endpoint, {
            method: "PATCH",
            body: data ? JSON.stringify(data) : undefined,
        });
    }

    static delete<T = unknown>(endpoint: string) {
        return this.request<T>(endpoint, { method: "DELETE" });
    }
}
