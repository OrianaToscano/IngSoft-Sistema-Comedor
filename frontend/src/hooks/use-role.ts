import { useToken } from "@/contexts/TokenContext.tsx";
import { getRoleFromToken } from "@/lib/token";

export const useRole = () => {
  const [tokenState,] = useToken();

  if (tokenState.state !== "LOGGED_IN" || !tokenState.tokens.accessToken) {
    return null;
  }

  return getRoleFromToken(tokenState.tokens.accessToken);
};