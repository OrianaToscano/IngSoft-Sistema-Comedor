import { useToken } from "@/contexts/TokenContext.tsx";
import { TokenService } from "@/services/TokenService.ts";

export const useRole = () => {
  const [tokenState,] = useToken();

  if (tokenState.state !== "LOGGED_IN" || !tokenState.tokens.accessToken) {
    return null;
  }

  return TokenService.getRoleFromToken(tokenState.tokens.accessToken);
};