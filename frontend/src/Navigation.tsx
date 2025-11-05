import {Redirect, Route, Switch} from "wouter";

import { CartSidebar } from "@/components/Cart/CartSidebar";
import {MenuScreen} from "@/screens/MenuScreen";
import {MenuManagementScreen} from "@/screens/MenuManagementScreen";
import {StockManagementScreen} from "@/screens/StockManagementScreen";
import {IngredientStockScreen} from "@/screens/IngredientStockScreen";
import { LoginScreen } from "@/screens/Auth/LoginScreen";
import { SignupScreen } from "@/screens/Auth/SignupScreen";
import { ForgotPasswordScreen } from "@/screens/ForgotPasswordScreen.tsx";
import { ChangePasswordScreen } from "@/screens/ChangePasswordScreen.tsx";
import { useToken } from "@/contexts/TokenContext.tsx";
import { EmployeeManagementScreen } from "@/screens/EmployeeManagementScreen";
import { StudentOrdersScreen } from "@/screens/StudentOrdersScreen.tsx";
import { OrdersManagementScreen } from "@/screens/OrdersManagementScreen";
import {AddFundsScreen} from "@/screens/AddFundsScreen.tsx";
import ChangeUserPhotoScreen from "@/screens/ChangeUserPhotoScreen.tsx";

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