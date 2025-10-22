import { ROLE_ADMIN, ROLE_EMPLOYEE, ROLE_USER } from "@/config/roles";

export interface DecodedToken {
  sub: string;
  role: typeof ROLE_USER | typeof ROLE_EMPLOYEE | typeof ROLE_ADMIN;
  exp: number;
}

export const getRoleFromToken = (token: string): DecodedToken["role"] | null => {
  const decodedToken = decodeToken(token);
  if (decodedToken?.exp && Date.now() / 1000 > decodedToken.exp) return null;

  return decodedToken?.role ?? null;
};

const decodeToken = (token: string) => {
  try {
    const payload = getBase64UrlPayload(token)
    return JSON.parse(atob(payload));
  } catch {
    return null;
  }
};

const getBase64UrlPayload = (token: string) => {
  const payload = token.split(".")[1];
  const base64 = payload.replace(/-/g, "+").replace(/_/g, "/");

  return base64.padEnd(base64.length + (4 - (base64.length % 4)) % 4, "=");
};