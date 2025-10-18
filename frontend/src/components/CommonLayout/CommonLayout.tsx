import React from "react";
import {Link} from "wouter";

import {ErrorBoundary} from "@/components/ErrorBoundary/ErrorBoundary";
import { useToken } from "@/services/TokenContext";


export const CommonLayout = ({children}: React.PropsWithChildren) => {
    const [tokenState] = useToken();

    return (
        <main className="min-h-screen bg-background">
            <header className="border-b border-border bg-card/50 backdrop-blur-sm sticky top-0 z-10">
                <div className="container mx-auto px-4 py-6">
                    <div className="flex items-center justify-between">
                        <div>
                            <h1 className="text-3xl font-bold text-balance">Menú del Comedor</h1>
                            <p className="text-muted-foreground mt-1">Facultad de Ingeniería</p>
                        </div>
                        <nav className="flex items-center gap-6">
                            {tokenState.state === "LOGGED_OUT" ? <LoggedOutLinks /> : <LoggedInLinks />}
                        </nav>
                    </div>
                </div>
            </header>
            <ErrorBoundary>{children}</ErrorBoundary>
            <footer className="border-t border-border bg-card/50 mt-16">
                <div className="container mx-auto px-4 py-8">
                    <div className="grid grid-cols-1 md:grid-cols-3 gap-6 text-sm">
                        <div>
                            <h3 className="font-semibold mb-2 text-foreground">Gestión de Stock</h3>
                            <p className="text-muted-foreground leading-relaxed">
                                Actualización en tiempo real
                                <br/>
                                Alertas automáticas de stock bajo
                            </p>
                        </div>
                        <div>
                            <h3 className="font-semibold mb-2 text-foreground">Información</h3>
                            <p className="text-muted-foreground leading-relaxed">
                                Control de inventario
                                <br/>
                                Reportes disponibles
                            </p>
                        </div>
                        <div>
                            <h3 className="font-semibold mb-2 text-foreground">Contacto</h3>
                            <p className="text-muted-foreground leading-relaxed">
                                stock@facultad.edu
                                <br/>
                                Tel: +34 123 456 789
                            </p>
                        </div>
                    </div>
                </div>
            </footer>
        </main>
    );
};


const LoggedOutLinks = () => {
    return (
        <>
            <Link href={"/login"}
                  className="text-sm font-medium text-primary hover:underline">
                Log in
            </Link>

            <Link href={"/signup"}
                  className="text-sm font-medium text-primary hover:underline">
                Sign up
            </Link>

            <Link href={"/ver-menu"}
                  className="text-sm font-medium text-primary hover:underline">
                Ver menú
            </Link>
        </>
    );
};

const LoggedInLinks = () => {
    const [, setTokenState] = useToken();

    const logOut = () => {
        setTokenState({ state: "LOGGED_OUT" });
    };

    return (
        <>
            <Link href={"/ver-menu"}
                  className="text-sm font-medium text-primary hover:underline">
                Ver menú
            </Link>

            <Link href={"/gestionar-stock"}
                  className="text-sm font-medium text-primary hover:underline">
                Gestionar stock
            </Link>

            <Link href={"/gestionar-menu"}
                  className="text-sm font-medium text-primary hover:underline">
                Gestionar menú
            </Link>

            <Link href={"/gestionar-inventario"}
                  className="text-sm font-medium text-primary hover:underline">
                Gestionar inventario
            </Link>

            <button onClick={logOut}
                    className="px-4 py-2 rounded-md text-sm font-medium transition-colors bg-primary text-primary-foreground hover:bg-primary/90">
                Log out
            </button>
        </>
    );
};
