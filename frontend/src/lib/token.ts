import { ROLE_ADMIN, ROLE_EMPLOYEE, ROLE_USER } from "@/config/roles";

export interface DecodedToken {
  sub: string;
  role: typeof ROLE_USER | typeof ROLE_EMPLOYEE | typeof ROLE_ADMIN;
  exp: number;
}

export const isTokenValid = (token: string): boolean => {
  const decodedToken = decodeToken(token);
  return !isDecodedTokenExpired(decodedToken);
}

export const getRoleFromToken = (token: string): DecodedToken["role"] | null => {
  const decodedToken = decodeToken(token);
  if (isDecodedTokenExpired(decodedToken)) return null;

  return decodedToken?.role ?? null;
};

const isDecodedTokenExpired = (decodedToken: DecodedToken | null) => {
  return decodedToken?.exp && Date.now() / 1000 > decodedToken.exp
};

const decodeToken = (token: string): DecodedToken | null => {
  try {
    const payload = getBase64UrlPayload(token)
    return JSON.parse(atob(payload)) as DecodedToken;
  } catch {
    return null;
  }
};

const getBase64UrlPayload = (token: string) => {
  const payload = token.split(".")[1];
  const base64 = payload.replace(/-/g, "+").replace(/_/g, "/");

  return base64.padEnd(base64.length + (4 - (base64.length % 4)) % 4, "=");
};