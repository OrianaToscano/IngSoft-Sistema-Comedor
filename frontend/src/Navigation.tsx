import {Redirect, Route, Switch} from "wouter";

import {LoginScreen} from "@/screens/LoginScreen";
import {MenuScreen} from "@/screens/MenuScreen";
import {MenuManagementScreen} from "@/screens/MenuManagementScreen";
import {SignupScreen} from "@/screens/SignupScreen";
import {useToken} from "@/services/TokenContext";
import {UnderConstruction} from "@/components/UnderConstruction/UnderConstruction.tsx";

export const Navigation = () => {
    const [tokenState] = useToken();
    switch (tokenState.state) {
        case "LOGGED_IN":
            return (
                <Switch>
                    <Route path="/menu">
                        <MenuScreen/>
                    </Route>
                    <Route path="/gestionar-menu">
                        <MenuManagementScreen/>
                    </Route>
                    <Route path="/mis-pedidos">
                        <UnderConstruction/>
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
                        <LoginScreen/>
                    </Route>
                    <Route path="/signup">
                        <SignupScreen/>
                    </Route>
                    <Route>
                        <Redirect href="/signup"/>
                    </Route>
                </Switch>
            );
        default:
            // Make the compiler check this is unreachable
            return tokenState satisfies never;
    }
};
