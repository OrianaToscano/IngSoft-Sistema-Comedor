import { render } from "@testing-library/react";
import { describe, it, expect } from "vitest";
import {App} from "@/App";
import { QueryClientProvider } from "@tanstack/react-query";
import { appQueryClient } from "@/config/app-query-client";

describe("App", () => {
    it("renderiza sin crashear", () => {
        const { container } = render(
            <QueryClientProvider client={appQueryClient}>
                <App />
            </QueryClientProvider>
        );
        expect(container).toBeTruthy();
    });
});
