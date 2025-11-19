import { useRole } from "@/hooks/use-role";
import { LoggedOutNavbar } from "@/components/Navbars/LoggedOutNavbar";
import { NavbarCreator } from "@/components/Navbars/NavbarCreator";
import { NavbarDirector } from "@/lib/navbar/navbarDirector.ts";
import { ROLE_ADMIN, ROLE_EMPLOYEE, ROLE_USER } from "@/config/constants/roles.ts";

export const Navbar = () => {
  const role = useRole();

  if (!role) return <LoggedOutNavbar />;

  let navbarLinks;

  switch (role) {
    case ROLE_ADMIN:
      navbarLinks = NavbarDirector.createAdminNavbar();
      break;
    case ROLE_EMPLOYEE:
      navbarLinks = NavbarDirector.createEmployeeNavbar();
      break;
    case ROLE_USER:
    default:
      navbarLinks = NavbarDirector.createUserNavbar();
  }

  return <NavbarCreator links={navbarLinks}/>;
}