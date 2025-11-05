import {useMemo} from 'react';
import {useToken} from "@/contexts/TokenContext.tsx";
import {jwtDecode} from 'jwt-decode';


interface JwtPayload {
    sub: string;
    role: string;
    iat: number;
    exp: number;
}


export const useAuth = () => {
    const [tokenState] = useToken();

    return useMemo(() => {
        if (tokenState.state !== "LOGGED_IN") {
            return {user: null, isLoading: false, isLoggedIn: false};
        }

        try {
            const decodedToken = jwtDecode<JwtPayload>(tokenState.tokens.accessToken);

            return {
                user: {
                    username: decodedToken.sub, role: decodedToken.role
                }, isLoading: false, isLoggedIn: true
            };
        } catch (error) {
            console.error("Error decodificando el token:", error);
            return {user: null, isLoading: false, isLoggedIn: false};
        }

    }, [tokenState]);
};
