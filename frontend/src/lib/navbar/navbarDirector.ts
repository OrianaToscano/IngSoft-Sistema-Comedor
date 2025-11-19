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
      .buildUserOrders()
      .make();
  }

  static createEmployeeNavbar() {
    return new NavbarBuilder()
      .buildMenu()
      .buildStockManagement()
      .buildOrdersManagement()
      .make();
  }

  static createAdminNavbar() {
    return new NavbarBuilder()
      .buildMenu()
      .buildStockManagement()
      .buildOrdersManagement()
      .buildMenuManagement()
      .buildInventoryManagement()
      .buildEmployeeManagement()
      .buildPromoManagement()
      .make();
  }
}