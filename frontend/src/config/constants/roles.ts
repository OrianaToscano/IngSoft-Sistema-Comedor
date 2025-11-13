export const ROLE_USER = "USER";
export const ROLE_EMPLOYEE = "EMPLOYEE";
export const ROLE_ADMIN = "ADMIN";

export enum UserRole {
    USER = ROLE_USER,
    EMPLOYEE = ROLE_EMPLOYEE,
    ADMIN = ROLE_ADMIN,
}

export const UserRoleLabels: Record<UserRole, string> = {
    [UserRole.USER]: "Usuario",
    [UserRole.EMPLOYEE]: "Empleado",
    [UserRole.ADMIN]: "Administrador",
}