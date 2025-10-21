import { NavbarBuilder } from "./navbarBuilder";

export class NavbarDirector {
  static createLoggedOutNavbar() {
    return new NavbarBuilder()
      .buildMenu()
      .buildLogIn()
      .buildSignUp()
      .make();
  }

  static createUserNavbar() {
    return new NavbarBuilder()
      .buildMenu()
      .make();
  }

  static createEmployeeNavbar() {
    return new NavbarBuilder()
      .buildMenu()
      .buildStockManagement()
      .make();
  }

  static createAdminNavbar() {
    return new NavbarBuilder()
      .buildMenu()
      .buildStockManagement()
      .buildMenuManagement()
      .buildInventoryManagement()
      .buildEmployeeManagement()
      .make();
  }
}