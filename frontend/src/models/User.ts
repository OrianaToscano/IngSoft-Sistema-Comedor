import {z} from "zod";

export const UserCreateSchema = z.object({
    username: z.string().min(1, "El nombre de usuario es obligatorio"),
    password: z.string().min(6, "La contraseña debe tener al menos 6 caracteres"),
    role: z.string().min(1, "El rol es obligatorio"),
    name: z.string().min(1, "El nombre es obligatorio"),
    surname: z.string().min(1, "El apellido es obligatorio"),
    email: z.email("Email inválido"),
    age: z.number().min(0, "La edad debe ser positiva"),
    gender: z.string().min(1, "El género es obligatorio"),
    address: z.string().min(1, "La dirección es obligatoria"),
    photoUrl: z.url().optional(),
});

export type UserCreate = z.infer<typeof UserCreateSchema>;

export const LoginSchema = z.object({
    username: z.string().min(1, "El nombre de usuario es obligatorio"),
    password: z.string().min(1, "La contraseña es obligatoria"),
});

export type LoginRequest = z.infer<typeof LoginSchema>;

export const AuthResponseSchema = z.object({
    accessToken: z.string().min(1),
    refreshToken: z.string().min(1),
});

export type AuthResponse = z.infer<typeof AuthResponseSchema>;

export const UserSchema = z.object({
    address: z.string(),
    age: z.number(),
    email: z.string(),
    gender: z.string(),
    name: z.string(),
    role: z.string(),
    surname: z.string(),
    username: z.string(),
});

export type User = z.infer<typeof UserSchema>;

export const UserProfileSchema = z.object({
    name: z.string(),
    surname: z.string(),
    credit: z.number(),
    photoUrl: z.url().optional()
});

export type UserProfile = z.infer<typeof UserProfileSchema>;

export const ForgotPasswordSchema = z.object({
    email: z.email("Ingresá un email válido"),
});

export type ForgotPasswordInput = z.infer<typeof ForgotPasswordSchema>;

export const ChangePasswordSchema = z.object({
    token: z.string().min(1, "Token inválido"),
    newPassword: z.string().min(6, "La contraseña debe tener al menos 6 caracteres"),
});

export type ChangePasswordInput = z.infer<typeof ChangePasswordSchema>;


export const SimpleUserSchema = z.object({
    username: z.string(),
    name: z.string(),
    surname: z.string(),
});
