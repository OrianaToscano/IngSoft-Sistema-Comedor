import {StrictMode} from "react";
import {createRoot} from "react-dom/client";

import {App} from "@/App";
import {Toaster} from "@/components/ui/Toaster"

import "./styles/globals.css";
import "./styles/index.css"

createRoot(document.getElementById("root")!).render(
    <StrictMode>
        <App/>
        <Toaster/>
    </StrictMode>,
);
