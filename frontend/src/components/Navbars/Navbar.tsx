import { useRole } from "@/hooks/use-role";
import { LoggedOutNavbar } from "@/components/Navbars/LoggedOutNavbar";
import { NavbarCreator } from "@/components/Navbars/NavbarCreator";
import { NavbarDirector } from "@/lib/navbar/navbarDirector.ts";

export const Navbar = () => {
  const role = useRole();

  if (!role) return <LoggedOutNavbar />;

  let navbarLinks;

  switch (role) {
    case "ADMIN":
      navbarLinks = NavbarDirector.createAdminNavbar();
      break;
    case "EMPLOYEE":
      navbarLinks = NavbarDirector.createEmployeeNavbar();
      break;
    case "USER":
    default:
      navbarLinks = NavbarDirector.createUserNavbar();
  }

  return <NavbarCreator links={navbarLinks}/>;
}