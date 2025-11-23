import { QueryClientProvider } from "@tanstack/react-query";

import { Navigation } from "@/Navigation";
import { appQueryClient } from "@/config/app-query-client";
import { TokenProvider } from "@/contexts/TokenContext.tsx";
import { CartProvider } from "@/contexts/CartContext";
import { ApiService } from "@/services/ApiServices";
import { useRefresh } from "@/services/AuthServices";

function ApiServiceInitializer() {
    const refreshMutation = useRefresh();

    const refreshHandler = async (): Promise<void> => {
        await refreshMutation.mutateAsync();
    };

    ApiService.setRefreshHandler(refreshHandler);

    return null;
}

export function App() {
    return (
        <QueryClientProvider client={appQueryClient}>
            <TokenProvider>
                <CartProvider>
                    <ApiServiceInitializer />
                    <Navigation />
                </CartProvider>
            </TokenProvider>
        </QueryClientProvider>
    )
}