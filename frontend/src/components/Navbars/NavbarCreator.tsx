import {Link} from "wouter";
import {useToken} from "@/contexts/TokenContext.tsx";
import {useGetUserProfile} from "@/services/UserServices.ts"
import React, {useEffect, useRef, useState} from "react";
import {CartIcon} from "@/components/Cart/CartIcon";
import {ChevronDown, Menu, User} from "lucide-react";

export const NavbarCreator: React.FC<NavbarCreatorProps> = ({links}) => {
    const [, setTokenState] = useToken();
    const { data, isLoading } = useGetUserProfile();;

    const [openUserMenu, setOpenUserMenu] = useState(false);
    const [openDropdown, setOpenDropdown] = useState<string | null>(null);
    const menuRef = useRef<HTMLDivElement>(null);

    const logOut = () => setTokenState({state: "LOGGED_OUT"});

    const employeeRoutes = ["/gestionar-stock", "/gestionar-pedidos"];
    const adminRoutes = ["/gestionar-menu", "/gestionar-inventario", "/gestionar-empleados"];

    const employeeLinks = links.filter((link) => employeeRoutes.includes(link.to));
    const adminLinks = links.filter((link) => adminRoutes.includes(link.to));
    const ungroupedLinks = links.filter((link) => !employeeRoutes.includes(link.to) && !adminRoutes.includes(link.to));

    useEffect(() => {
        const handleClickOutside = (e: MouseEvent) => {
            if (menuRef.current && !menuRef.current.contains(e.target as Node)) {
                setOpenUserMenu(false);
                setOpenDropdown(null);
            }
        };
        document.addEventListener("mousedown", handleClickOutside);
        return () => document.removeEventListener("mousedown", handleClickOutside);
    }, []);

    useEffect(() => {
        console.log('User data updated:', data);
        console.log('Loading state:', isLoading);
    }, [data, isLoading]);

    const Dropdown = ({title, links}: { title: string; links: LinkItem[] }) => (
        <div className="relative">
            <button
                onClick={() =>
                    setOpenDropdown((prev) => (prev === title ? null : title))
                }
                className="flex items-center gap-1 text-sm font-medium text-foreground hover:text-primary transition-colors"
            >
                {title}
                <ChevronDown className="w-4 h-4"/>
            </button>

            {openDropdown === title && (
                <div className="absolute left-0 top-8 bg-background shadow-lg rounded-lg py-2 min-w-[180px] border border-border z-50 origin-top animate-in fade-in zoom-in-95 duration-150">
                    {links.map((link) => (
                        <Link
                            key={link.to}
                            href={link.to}
                            className="block px-4 py-2 hover:bg-muted transition-colors text-sm"
                        >
                            {link.label}
                        </Link>
                    ))}
                </div>
            )}
        </div>
    );

    return (
        <div className="flex items-center gap-6 relative" ref={menuRef}>
            <button className="p-2 rounded-md hover:bg-muted transition-colors md:hidden">
                <Menu className="w-6 h-6 text-foreground"/>
            </button>

            <div className="hidden md:flex items-center gap-6">
                {ungroupedLinks.map((link) => (
                    <Link
                        key={link.to}
                        href={link.to}
                        className="text-sm font-medium text-foreground hover:text-primary transition-colors"
                    >
                        {link.label}
                    </Link>
                ))}
                {employeeLinks.length > 0 && <Dropdown title="Gestión" links={employeeLinks}/>}
                {adminLinks.length > 0 && <Dropdown title="Administrador" links={adminLinks}/>}
            </div>

            <button className="p-2 rounded-full hover:bg-muted transition-colors">
                <CartIcon/>
            </button>

            <div className="relative">
                <button
                    onClick={() => setOpenUserMenu((p) => !p)}
                    className="w-10 h-10 rounded-full hover:bg-muted transition-colors overflow-hidden flex items-center justify-center"
                >
                    {isLoading ? (
                        <div className="w-full h-full rounded-full bg-muted animate-pulse"/>
                    ) : data && data.photoUrl ? (
                        <img
                            src={`${data.photoUrl}?t=${new Date().getTime()}`}
                            alt={`${data.name} ${data.surname}`}
                            className="w-full h-full rounded-full object-cover"
                        />
                    ) : (
                        <User className="w-6 h-6 text-foreground"/>
                    )}
                </button>

                {openUserMenu && (
                    <div
                        className="absolute right-0 top-12 bg-background shadow-lg rounded-lg py-2 min-w-[200px] border border-border z-50 origin-top animate-in fade-in zoom-in-95 duration-150">
                        <div className="px-4 py-3">
                            <div className="text-sm font-semibold text-foreground">
                                {data ? `${data.name} ${data.surname}` : "Cargando..."}
                            </div>
                            <div className="text-sm text-muted-foreground mt-1">
                                Créditos: $ {data?.credit ?? 0}
                            </div>
                        </div>
                        <Link
                            href={"/sumar-creditos"}
                            className="block px-4 py-3 hover:bg-muted transition-colors text-sm">
                            Sumar Créditos
                        </Link>

                        <Link
                            href={"/subir-foto"}
                            className="block px-4 py-3 hover:bg-muted transition-colors text-sm">
                            Cambiar la foto de perfil
                        </Link>

                        <Link
                            href={"/ver-pedidos"}
                            className="block px-4 py-3 hover:bg-muted transition-colors text-sm">
                            Mis pedidos
                        </Link>

                        <button
                            onClick={logOut}
                            className="w-full text-left px-4 py-3 text-destructive hover:bg-muted transition-colors">
                            Cerrar sesión
                        </button>
                    </div>
                )}

            </div>
        </div>
    );
};

interface LinkItem {
    label: string;
    to: string;
}

interface NavbarCreatorProps {
    links: LinkItem[];
}
