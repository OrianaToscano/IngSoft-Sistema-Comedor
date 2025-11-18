import { render, screen } from "@testing-library/react";
import { describe, it, expect, vi, beforeEach } from "vitest";
import { App } from "@/App";

vi.mock("@/services/TokenService", () => ({
    TokenService: {
        getStoredTokens: vi.fn(() => null),
        clearStoredTokens: vi.fn(),
        isTokenValid: vi.fn(() => false),
        getUsernameFromToken: vi.fn(() => null),
    },
}));

vi.mock("@/components/Cart/CartSidebar", () => ({
    CartSidebar: () => <div data-testid="cart-sidebar">Cart Sidebar</div>,
}));

vi.mock("@/screens/Menu/MenuScreen", () => ({
    MenuScreen: () => <div data-testid="menu-screen">Menu Screen</div>,
}));

vi.mock("@/screens/Auth/LoginScreen", () => ({
    LoginScreen: () => <div data-testid="login-screen">Login Screen</div>,
}));

vi.mock("@/screens/Auth/SignupScreen", () => ({
    SignupScreen: () => <div>Signup Screen</div>,
}));

vi.mock("@/screens/Auth/ForgotPassword/ForgotPasswordScreen", () => ({
    ForgotPasswordScreen: () => <div>Forgot Password Screen</div>,
}));

vi.mock("@/screens/Auth/ForgotPassword/ChangePasswordScreen", () => ({
    ChangePasswordScreen: () => <div>Change Password Screen</div>,
}));

vi.mock("wouter", () => ({
    Redirect: ({ href }: { href: string }) => (
        <div data-testid={`redirect-to-${href}`}>Redirect to {href}</div>
    ),
    Route: ({ children }: { children: React.ReactNode }) => children,
    Switch: ({ children }: { children: React.ReactNode }) => (
        <div data-testid="router-switch">{children}</div>
    ),
}));

describe("App", () => {
    beforeEach(() => {
        vi.clearAllMocks();
    });

    it("renderiza sin crashear", () => {
        const { container } = render(<App />);
        expect(container).toBeInTheDocument();
    });

    it("renderiza el CartSidebar", () => {
        render(<App />);
        expect(screen.getByTestId("cart-sidebar")).toBeInTheDocument();
    });

    it("renderiza el router switch", () => {
        render(<App />);
        expect(screen.getByTestId("router-switch")).toBeInTheDocument();
    });
});

describe("App - Usuario no logueado", () => {
    it("muestra las pantallas públicas", () => {
        render(<App />);
        expect(screen.getByTestId("menu-screen")).toBeInTheDocument();
    });
});