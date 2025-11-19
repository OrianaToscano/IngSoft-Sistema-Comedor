export class NavbarBuilder {
  private links: { label: string; to: string }[] = [];

  buildLogIn() {
    this.links.push({ label: "Log in", to: "/login"})
    return this
  }

  buildSignUp() {
    this.links.push({ label: "Sign up", to: "/signup"})
    return this
  }

  buildMenu() {
    this.links.push({ label: "Ver menú", to: "/menu"})
    return this;
  }

  buildStockManagement() {
    this.links.push({ label: "Gestionar stock", to: "/gestionar-stock"})
    return this;
  }

  buildOrdersManagement() {
    this.links.push({ label: "Gestionar pedidos", to: "/gestionar-pedidos"})
    return this
  }

  buildMenuManagement() {
    this.links.push({ label: "Gestionar menú", to: "/gestionar-menu"})
    return this;
  }

  buildInventoryManagement() {
    this.links.push({ label: "Gestionar inventario", to: "/gestionar-inventario"})
    return this;
  }

  buildEmployeeManagement() {
    this.links.push({ label: "Gestionar empleados", to: "/gestionar-empleados"})
    return this;
  }

  buildUserOrders(){
      this.links.push({ label: "Ver pedidos", to:"/ver-pedidos"})
      return this;
  }

  buildPromoManagement(){
      this.links.push({ label: "Gestionar promos", to:"/gestionar-promos"})
      return this;
  }

  make() {
    return this.links;
  }
}