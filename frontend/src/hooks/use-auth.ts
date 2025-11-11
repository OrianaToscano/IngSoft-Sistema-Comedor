import { useMemo } from 'react';
import { useToken } from "@/contexts/TokenContext";
import { TokenService } from '@/services/TokenService.ts';

export const useAuth = () => {
    const [tokenState] = useToken();

    return useMemo(() => {
        if (tokenState.state !== "LOGGED_IN") {
            return { user: null, isLoading: false, isLoggedIn: false };
        }

        const user = TokenService.getUserFromToken(tokenState.tokens.accessToken);

        return {
            user,
            isLoading: false,
            isLoggedIn: !!user
        };
    }, [tokenState]);
};