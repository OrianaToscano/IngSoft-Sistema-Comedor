import { Link } from "wouter";
import { useToken } from "@/contexts/TokenContext.tsx";
import React from "react";
import { CartIcon } from "@/components/Cart/CartIcon";

export const NavbarCreator: React.FC<NavbarCreatorProps> = ({links}) => {
  const [, setTokenState] = useToken();

  const logOut = () => setTokenState({ state: "LOGGED_OUT" });

  return (
    <>
      {
        links.map((link) => (
          <Link
            key={link.to}
            href={link.to}
            className="text-sm font-medium text-primary hover:underline"
          >
            {link.label}
          </Link>
        ))}
        <CartIcon/>
        <button onClick={logOut}
              className="px-4 py-2 rounded-md text-sm font-medium transition-colors bg-primary text-primary-foreground hover:bg-primary/90">
            Log out
        </button>
    </>
  );
};

interface LinkItem {
  label: string;
  to: string;
}

interface NavbarCreatorProps {
  links: LinkItem[];
}
