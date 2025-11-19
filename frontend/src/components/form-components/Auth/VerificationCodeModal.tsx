import React, { useState } from "react";
import { Button } from "@/components/ui/Button";

interface VerificationCodeModalProps {
    email: string;
    onClose: () => void;
    onSubmit: (code: string) => void;
    onResend: () => void;
    errorMessage?: string | null;
    isLoading?: boolean;
}

export const VerificationCodeModal: React.FC<VerificationCodeModalProps> = ({
    email,
    onClose,
    onSubmit,
    onResend,
    errorMessage,
    isLoading = false
}) => {
    const [digits, setDigits] = useState<string[]>(Array(6).fill(""));
    const [localError, setLocalError] = useState<string | null>(null);

    const handleChange = (value: string, index: number) => {
        if (!/^\d?$/.test(value)) return;

        const newDigits = [...digits];
        newDigits[index] = value;
        setDigits(newDigits);

        if (value && index < 5) {
            document.getElementById(`code-input-${index + 1}`)?.focus();
        }
    };

    const handleKeyDown = (e: React.KeyboardEvent<HTMLInputElement>, index: number) => {
        if (!/^\d?$/.test(e.key)) return;

        const newDigits = [...digits];

        if (e.key === "Backspace") newDigits[index] = "";
        else if (newDigits[index]) newDigits[index] = e.key;
        else return;

        setDigits(newDigits);
    };

    const handlePaste = (e: React.ClipboardEvent<HTMLInputElement>) => {
        e.preventDefault();

        const paste = e.clipboardData.getData("Text").replace(/\D/g, "");
        if (paste.length !== 6) return;

        setDigits(paste.split(""));

        document.getElementById(`code-input-5`)?.focus();
    };

    const handleSubmit = () => {
        const code = digits.join("");

        if (code.length !== 6) {
            setLocalError("El código debe tener 6 dígitos.");
            return;
        }

        setLocalError(null);
        onSubmit(code);
    };

    return (
        <div className="fixed inset-0 bg-black/70 flex items-center justify-center z-50">
            <div className="bg-background rounded-2xl p-6 w-full max-w-md border border-border shadow-lg">
                <h2 className="text-xl font-semibold text-foreground mb-3 text-center">
                    Confirmá tu email
                </h2>

                <p className="text-sm text-muted-foreground mb-5 text-center">
                    Enviamos un código a:
                    <br />
                    <span className="font-medium text-foreground break-all">
                        {email}
                    </span>
                </p>

                <label className="block text-sm mb-2 text-foreground text-center">
                    Código de verificación
                </label>

                <div className="flex justify-center gap-2 mb-3">
                    {Array.from({ length: 6 }).map((_, index) => (
                        <input
                            key={index}
                            id={`code-input-${index}`}
                            type="text"
                            inputMode="numeric"
                            maxLength={1}
                            value={digits[index]}
                            onChange={(e) => handleChange(e.target.value, index)}
                            onKeyDown={(e) => handleKeyDown(e, index)}
                            onPaste={(e) => handlePaste(e)}
                            className={`w-10 h-12 text-center text-xl font-semibold border rounded-md
                bg-background outline-none focus:ring-2 transition-all
                ${
                                localError || errorMessage
                                    ? "border-red-500 focus:ring-red-500"
                                    : "border-input focus:ring-ring"
                            } text-foreground`}
                        />
                    ))}
                </div>

                {(localError || errorMessage) && (
                    <p className="text-destructive text-xs text-center mt-1 mb-3">
                        {localError ?? errorMessage}
                    </p>
                )}

                <button
                    className="text-xs text-blue-500 hover:underline block mx-auto hover:cursor-pointer"
                    onClick={onResend}
                    disabled={isLoading}
                >
                    ¿No recibiste el código? Reenviar
                </button>

                <div className="flex justify-end gap-2 mt-6">
                    <Button variant="secondary" onClick={onClose}>
                        Cancelar
                    </Button>

                    <Button onClick={handleSubmit} disabled={isLoading}>
                        {isLoading ? "Validando..." : "Confirmar"}
                    </Button>
                </div>
            </div>
        </div>
    );
};
