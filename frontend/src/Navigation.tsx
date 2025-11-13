import {Redirect, Route, Switch} from "wouter";

import { CartSidebar } from "@/components/Cart/CartSidebar";
import {MenuScreen} from "@/screens/Menu/MenuScreen.tsx";
import {MenuManagementScreen} from "@/screens/Menu/MenuManagementScreen.tsx";
import {StockManagementScreen} from "@/screens/Ingredients/StockManagementScreen.tsx";
import {IngredientStockScreen} from "@/screens/Ingredients/IngredientStockScreen.tsx";
import { LoginScreen } from "@/screens/Auth/LoginScreen";
import { SignupScreen } from "@/screens/Auth/SignupScreen";
import { ForgotPasswordScreen } from "@/screens/Auth/ForgotPassword/ForgotPasswordScreen.tsx";
import { ChangePasswordScreen } from "@/screens/Auth/ForgotPassword/ChangePasswordScreen.tsx";
import { useToken } from "@/contexts/TokenContext.tsx";
import { EmployeeManagementScreen } from "@/screens/User/EmployeeManagementScreen.tsx";
import { StudentOrdersScreen } from "@/screens/Orders/StudentOrdersScreen.tsx";
import { OrdersManagementScreen } from "@/screens/Orders/OrdersManagementScreen.tsx";
import { AddFundsScreen} from "@/screens/User/AddFundsScreen.tsx";
import { ChangeUserPhotoScreen } from "@/screens/User/ChangeUserPhotoScreen.tsx";
import { PromosManagementScreen } from "@/screens/Promos/PromosManagementScreen.tsx";

export const Navigation = () => {
    const [tokenState] = useToken();

    const renderRoutes = () => {
        switch (tokenState.state) {
            case "LOGGED_IN":
            case "REFRESHING":
                return (
                    <Switch>
                        <Route path="/menu">
                            <MenuScreen/>
                        </Route>
                        <Route path="/gestionar-stock">
                            <IngredientStockScreen/>
                        </Route>
                        <Route path="/gestionar-pedidos">
                            <OrdersManagementScreen/>
                        </Route>
                        <Route path="/ver-pedidos">
                            <StudentOrdersScreen />
                        </Route>
                        <Route path="/sumar-creditos">
                            <AddFundsScreen />
                        </Route>
                        <Route path="/subir-foto">
                            <ChangeUserPhotoScreen />
                        </Route>
                        <Route path="/gestionar-menu">
                            <MenuManagementScreen/>
                        </Route>
                        <Route path="/gestionar-inventario">
                            <StockManagementScreen/>
                        </Route>
                        <Route path="/gestionar-empleados">
                            <EmployeeManagementScreen/>
                        </Route>
                        <Route path="/gestionar-promos">
                            <PromosManagementScreen/>
                        </Route>
                        <Route path="/">
                            <MenuScreen/>
                        </Route>
                        <Route>
                            <Redirect href="/"/>
                        </Route>
                    </Switch>
                );
            case "LOGGED_OUT":
                return (
                    <Switch>
                        <Route path="/login">
                            <LoginScreen />
                        </Route>
                        <Route path="/signup">
                            <SignupScreen />
                        </Route>
                        <Route path="/olvide-mi-contraseña">
                            <ForgotPasswordScreen/>
                        </Route>
                        <Route path="/recuperar-contraseña">
                            <ChangePasswordScreen/>
                        </Route>
                        <Route path="/menu">
                            <MenuScreen/>
                        </Route>
                        <Route>
                            <Redirect href="/menu" />
                        </Route>
                    </Switch>
                );
            default:
                // Make the compiler check this is unreachable
                return tokenState satisfies never;
        }
    }

    return (
        <>
            <CartSidebar />
            {renderRoutes()}
        </>
    )
};