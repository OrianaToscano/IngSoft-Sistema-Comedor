import { Link } from "wouter";
import { NavbarDirector } from "@/lib/navbar/navbarDirector.ts";

export const LoggedOutNavbar = () => {
  const links = NavbarDirector.createLoggedOutNavbar();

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
    </>
  );
};