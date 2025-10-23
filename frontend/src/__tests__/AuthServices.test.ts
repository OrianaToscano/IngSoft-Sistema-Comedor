import { describe, it, expect } from "vitest";
import * as AuthServices from "@/services/AuthServices";

describe("AuthServices", () => {
    it("exporta hooks esperados", () => {
        expect(AuthServices).toHaveProperty("useLogin");
        expect(AuthServices).toHaveProperty("useSignup");
        expect(typeof AuthServices.useLogin).toBe("function");
        expect(typeof AuthServices.useSignup).toBe("function");
    });
});
