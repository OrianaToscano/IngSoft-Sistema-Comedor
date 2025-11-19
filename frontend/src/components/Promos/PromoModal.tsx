import React from "react";
import { PurchasableAutocomplete } from "@/components/form-components/AutoCompleteInputs/PurchasableAutocomplete";
import { Button } from "@/components/ui/Button";
import { createPromoModalRegistry, validatePromoFields, FieldDefinition, TempValues, FieldErrors} from "@/models/PromoBuild/PromoModalRegistry";
import { PromoButtonType } from "@/config/constants/promo-elements.ts";

interface PromoModalProps {
    selectedButton: PromoButtonType;
    tempValues: TempValues;
    errors: FieldErrors;
    onClose: () => void;
    onSave: () => void;
    onChange: (field: string, value: string | number | null | undefined) => void;
    onValidate: (errors: FieldErrors) => void;
    categories: string[];
}

export const PromoModal: React.FC<PromoModalProps> = ({
                                                          selectedButton,
                                                          tempValues,
                                                          errors,
                                                          onClose,
                                                          onSave,
                                                          onChange,
                                                          onValidate,
                                                          categories
                                                      }) => {
    // Usar el registro dinámico con las categorías
    const PromoModalRegistry = createPromoModalRegistry(categories);
    const fields = PromoModalRegistry[selectedButton] ?? [];

    const handleSave = (): void => {
        const validationErrors = validatePromoFields(selectedButton, tempValues, categories);
        if (Object.keys(validationErrors).length > 0) {
            onValidate(validationErrors);
            return;
        }
        onSave();
    };

    const handleInputChange = (fieldName: string, value: string): void => {
        const field = fields.find(f => f.name === fieldName);
        let processedValue: string | number | null = value;

        // Aplicar transformación numérica si el campo tiene validación numérica
        if (field?.validation?.some(rule => rule.type === "numeric") && value !== "") {
            const numericValue = value.replace(/[^\d.]/g, '');
            const parts = numericValue.split('.');
            if (parts.length > 2) {
                processedValue = parts[0] + '.' + parts.slice(1).join('');
            } else {
                processedValue = numericValue;
            }

            if (processedValue !== "" && !isNaN(Number(processedValue))) {
                processedValue = Number(processedValue);
            }
        }

        onChange(fieldName, processedValue);
    };

    const renderField = (field: FieldDefinition): JSX.Element => {
        const commonProps = {
            key: field.name,
            label: field.label,
            field: field.name,
            value: tempValues[field.name],
            error: errors[field.name],
            onChange: field.type === "input" ? handleInputChange : onChange,
            options: field.type === "select" ? field.options : undefined,
            placeholder: field.optional ? "(Opcional)" : "",
        };

        switch (field.type) {
            case "autocomplete":
                return (
                    <PurchasableAutocomplete
                        {...commonProps}
                        value={(tempValues[field.name] as number) ?? null}
                        onValueChange={(v: number | null) => onChange(field.name, v)}
                    />
                );

            case "select":
                return (
                    <div>
                        <label className="block text-sm mb-1 text-foreground">{field.label}</label>
                        <select
                            value={tempValues[field.name] ?? ""}
                            onChange={(e: React.ChangeEvent<HTMLSelectElement>) => onChange(field.name, e.target.value)}
                            className={`w-full px-3 py-2 rounded-md bg-background border ${
                                errors[field.name] ? "border-destructive" : "border-input"
                            } focus:border-ring focus:ring-1 focus:ring-ring outline-none text-foreground`}
                        >
                            <option value="">Seleccionar...</option>
                            {field.options?.map((opt) => (
                                <option key={opt.key} value={opt.key}>
                                    {opt.label}
                                </option>
                            ))}
                        </select>
                        {errors[field.name] && <div className="text-destructive text-xs mt-1">{errors[field.name]}</div>}
                    </div>
                );

            case "input":
            default:
                { const isNumericField = field.validation?.some(rule => rule.type === "numeric");
                return (
                    <div>
                        <label className="block text-sm mb-1 text-foreground">{field.label}</label>
                        <input
                            type="text"
                            inputMode={isNumericField ? "decimal" : "text"}
                            value={tempValues[field.name] ?? ""}
                            onChange={(e: React.ChangeEvent<HTMLInputElement>) => handleInputChange(field.name, e.target.value)}
                            className={`w-full px-3 py-2 rounded-md bg-background border ${
                                errors[field.name] ? "border-destructive" : "border-input"
                            } focus:border-ring focus:ring-1 focus:ring-ring outline-none text-foreground`}
                            placeholder={field.optional ? "(Opcional)" : ""}
                        />
                        {errors[field.name] && <div className="text-destructive text-xs mt-1">{errors[field.name]}</div>}
                    </div>
                ); }
        }
    };

    return (
        <div className="fixed inset-0 bg-black/70 flex items-center justify-center z-50">
            <div className="bg-background rounded-2xl p-6 w-full max-w-lg border border-border shadow-lg overflow-y-auto max-h-[90vh]">
                <h2 className="text-xl font-semibold text-foreground mb-4">{selectedButton}</h2>
                <div className="space-y-4">
                    {fields.map(renderField)}
                </div>
                <div className="flex justify-end gap-2 mt-6">
                    <Button variant="secondary" onClick={onClose}>
                        Cancelar
                    </Button>
                    <Button onClick={handleSave}>
                        Guardar
                    </Button>
                </div>
            </div>
        </div>
    );
};