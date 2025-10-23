import { describe, it, expect } from "vitest";
import { UserSchema } from "@/models/User";

describe("UserSchema", () => {
    const user = {
        username: "john",
        role: "admin",
        name: "John",
        surname: "Doe",
        email: "a@b.com",
        age: 25,
        gender: "M",
        address: "Street 1",
    };

    it("valida datos correctos", () => {
        expect(() => UserSchema.parse(user)).not.toThrow();
    });

});
