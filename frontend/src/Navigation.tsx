import {Redirect, Route, Switch} from "wouter";

import {MenuScreen} from "@/screens/MenuScreen";
import {MenuManagementScreen} from "@/screens/MenuManagementScreen";
import {StockManagementScreen} from "@/screens/StockManagementScreen";
import {IngredientStockScreen} from "@/screens/IngredientStockScreen";

export const Navigation = () => {
    return (
        <Switch>
            <Route path="/menu">
                <MenuScreen/>
            </Route>
            <Route path="/gestionar-stock">
                <IngredientStockScreen/>
            </Route>
            <Route path="/gestionar-menu">
                <MenuManagementScreen/>
            </Route>
            <Route path="/revisar-stock">
                <StockManagementScreen/>
            </Route>
            <Route path="/">
                <MenuScreen/>
            </Route>
            <Route>
                <Redirect href="/"/>
            </Route>
        </Switch>
    )
};
