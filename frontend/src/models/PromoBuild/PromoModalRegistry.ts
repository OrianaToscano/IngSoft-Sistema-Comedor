import {
    OperatorLabels,
    DiscountTypeLabels,
    WeekDayLabels,
    TimeOperatorLabels
} from "@/config/constants/promo-elements.ts"
import { UserRoleLabels } from "@/config/constants/roles.ts";
import { PromoConditionType, PromoActionType, PromoButtonType } from "@/config/constants/promo-elements.ts";
import {PaymentMethodLabels} from "@/config/constants/payment-methods.ts";

export type FieldType = "input" | "select" | "autocomplete";

export interface ValidationRule {
    type: "required" | "numeric" | "percentage" | "domain" | "exclusive" | "range";
    message?: string;
    fields?: string[];
    params?: Record<string, unknown>;
}

export interface FieldDefinition {
    name: string;
    label: string;
    type: FieldType;
    options?: { key: string; label: string }[];
    optional?: boolean;
    validation?: ValidationRule[];
}

export type TempValues = Record<string, string | number | null | undefined>;
export type FieldErrors = Record<string, string>;

type ValidatorFunction = (
    value: string | number | null | undefined,
    field: FieldDefinition,
    tempValues: TempValues,
    params?: Record<string, unknown>
) => string | null;

const validationRules: Record<string, ValidatorFunction> = {
    required: (value: string | number | null | undefined, field: FieldDefinition): string | null =>
        !field.optional && (value === undefined || value === null || value === "")
            ? `${field.label} es obligatorio`
            : null,

    numeric: (value: string | number | null | undefined): string | null =>
        value && value !== "" && isNaN(Number(value)) ? "Debe ser un número" : null,

    percentage: (value: string | number | null | undefined, _field: FieldDefinition, tempValues: TempValues): string | null => {
        if (!value || value === "") return null;
        const numValue = Number(value);
        const discountType = tempValues.tipoDescuento;
        return discountType === "PERCENTAGE" && (numValue < 0 || numValue > 100)
            ? "El porcentaje debe estar entre 0 y 100"
            : null;
    },

    domain: (value: string | number | null | undefined): string | null => {
        if (!value || typeof value !== "string" || value === "") return null;

        const domainValue = value.includes("@") ? value.split("@")[1] : value;
        const domainRegex = /^[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/;

        return !domainRegex.test(domainValue)
            ? "El dominio no tiene un formato válido"
            : null;
    },

    exclusive: (value: string | number | null | undefined, field: FieldDefinition, tempValues: TempValues, params?: Record<string, unknown>): string | null => {
        if (!params?.otherField) return null;

        const otherField = params.otherField as string;
        const otherValue = tempValues[otherField];
        const hasThis = value !== undefined && value !== null && value !== "";
        const hasOther = otherValue !== undefined && otherValue !== null && otherValue !== "";

        if (hasThis && hasOther) {
            const otherFieldLabel = params.otherFieldLabel as string || otherField;
            return `Solo puede ingresar ${field.label} O ${otherFieldLabel}, no ambos`;
        }

        return null;
    },

    range: (value: string | number | null | undefined, field: FieldDefinition, _tempValues: TempValues, params?: Record<string, unknown>): string | null => {
        if (value === undefined || value === null || value === "") return null;

        const numValue = Number(value);
        if (isNaN(numValue)) return "Debe ser un número";

        const min = params?.min as number;
        const max = params?.max as number;

        if (min !== undefined && numValue < min) {
            return `${field.label} debe ser al menos ${min}`;
        }
        if (max !== undefined && numValue > max) {
            return `${field.label} debe ser máximo ${max}`;
        }
        return null;
    }
};

export const createPromoModalRegistry = (categories: string[]): Record<PromoButtonType, FieldDefinition[]> => ({
    [PromoConditionType.BUY_PURCHASABLE]: [
        {
            name: "producto",
            label: "Producto",
            type: "autocomplete",
            validation: [{ type: "required" }]
        },
        {
            name: "condicion",
            label: "Condición",
            type: "select",
            options: Object.entries(OperatorLabels).map(([k, v]) => ({ key: k, label: v })),
            validation: [{ type: "required" }]
        },
        {
            name: "cantidad",
            label: "Cantidad",
            type: "input",
            validation: [
                { type: "numeric" },
                {
                    type: "exclusive",
                    params: {
                        otherField: "gastoMinimo",
                        otherFieldLabel: "Gasto mínimo"
                    }
                }
            ],
            optional: true
        },
        {
            name: "gastoMinimo",
            label: "Gasto mínimo (opcional)",
            type: "input",
            optional: true,
            validation: [
                { type: "numeric" },
                {
                    type: "exclusive",
                    params: {
                        otherField: "cantidad",
                        otherFieldLabel: "Cantidad"
                    }
                }
            ]
        },
    ],
    [PromoConditionType.BUY_CATEGORY]: [
        {
            name: "categoria",
            label: "Categoría",
            type: "select",
            options: categories.map((c) => ({ key: c, label: c })),
            validation: [{ type: "required" }]
        },
        {
            name: "condicion",
            label: "Condición",
            type: "select",
            options: Object.entries(OperatorLabels).map(([k, v]) => ({ key: k, label: v })),
            validation: [{ type: "required" }]
        },
        {
            name: "cantidad",
            label: "Cantidad",
            type: "input",
            validation: [
                { type: "numeric" },
                {
                    type: "exclusive",
                    params: {
                        otherField: "gastoMinimo",
                        otherFieldLabel: "Gasto mínimo"
                    }
                }
            ],
            optional: true
        },
        {
            name: "gastoMinimo",
            label: "Gasto mínimo (opcional)",
            type: "input",
            optional: true,
            validation: [
                { type: "numeric" },
                {
                    type: "exclusive",
                    params: {
                        otherField: "cantidad",
                        otherFieldLabel: "Cantidad"
                    }
                }
            ]
        },
    ],
    [PromoConditionType.SPENDS_TOTAL_PRICE]: [
        {
            name: "condicion",
            label: "Condición",
            type: "select",
            options: Object.entries(OperatorLabels).map(([k, v]) => ({ key: k, label: v })),
            validation: [{ type: "required" }]
        },
        {
            name: "monto",
            label: "Monto",
            type: "input",
            validation: [{ type: "required" }, { type: "numeric" }]
        },
    ],
    [PromoConditionType.USER_ROLE]: [
        {
            name: "rol",
            label: "Rol",
            type: "select",
            options: Object.entries(UserRoleLabels).map(([k, v]) => ({ key: k, label: v })),
            validation: [{ type: "required" }]
        },
    ],
    [PromoConditionType.DAY]: [
        {
            name: "dia",
            label: "Día",
            type: "select",
            options: Object.entries(WeekDayLabels).map(([k, v]) => ({ key: k, label: v })),
            validation: [{ type: "required" }]
        },
    ],
    [PromoConditionType.PAYMENT_METHOD]: [
        {
            name: "pago",
            label: "Método de pago",
            type: "select",
            options: Object.entries(PaymentMethodLabels).map(([k, v]) => ({ key: k, label: v })),
            validation: [{ type: "required" }]
        },
    ],
    [PromoConditionType.USER_MAIL]: [
        {
            name: "dominio",
            label: "Dominio (por ejemplo: @fi.uba.ar)",
            type: "input",
            validation: [{ type: "required" }, { type: "domain" }]
        },
    ],
    [PromoConditionType.TIME]: [
        {
            name: "operator",
            label: "Condición",
            type: "select",
            options: Object.entries(TimeOperatorLabels).map(([k, v]) => ({ key: k, label: v })),
            validation: [{ type: "required" }]
        },
        {
            name: "hour",
            label: "Hora (0-23)",
            type: "input",
            validation: [
                { type: "required" },
                { type: "numeric" },
                { type: "range", params: { min: 0, max: 23 } }
            ]
        },
        {
            name: "minute",
            label: "Minuto (0-59)",
            type: "input",
            validation: [
                { type: "required" },
                { type: "numeric" },
                { type: "range", params: { min: 0, max: 59 } }
            ]
        }
    ],

    [PromoActionType.ADD_PURCHASABLE]: [
        {
            name: "producto",
            label: "Producto",
            type: "autocomplete",
            validation: [{ type: "required" }]
        },
        {
            name: "cantidad",
            label: "Cantidad",
            type: "input",
            validation: [{ type: "required" }, { type: "numeric" }]
        },
        {
            name: "tipoDescuento",
            label: "Tipo de descuento",
            type: "select",
            options: Object.entries(DiscountTypeLabels).map(([k, v]) => ({ key: k, label: v })),
            validation: [{ type: "required" }]
        },
        {
            name: "valorDescuento",
            label: "Valor de descuento",
            type: "input",
            validation: [{ type: "required" }, { type: "numeric" }, { type: "percentage" }]
        },
    ],
    [PromoActionType.TOTAL_DISCOUNT]: [
        {
            name: "tipoDescuento",
            label: "Tipo de descuento",
            type: "select",
            options: Object.entries(DiscountTypeLabels).map(([k, v]) => ({ key: k, label: v })),
            validation: [{ type: "required" }]
        },
        {
            name: "valorDescuento",
            label: "Valor de descuento",
            type: "input",
            validation: [{ type: "required" }, { type: "numeric" }, { type: "percentage" }]
        },
    ],
    [PromoActionType.PURCHASABLE_DISCOUNT]: [
        {
            name: "producto",
            label: "Producto",
            type: "autocomplete",
            validation: [{ type: "required" }]
        },
        {
            name: "cantidad",
            label: "Cantidad",
            type: "input",
            validation: [{ type: "required" }, { type: "numeric" }]
        },
        {
            name: "tipoDescuento",
            label: "Tipo de descuento",
            type: "select",
            options: Object.entries(DiscountTypeLabels).map(([k, v]) => ({ key: k, label: v })),
            validation: [{ type: "required" }]
        },
        {
            name: "valorDescuento",
            label: "Valor de descuento",
            type: "input",
            validation: [{ type: "required" }, { type: "numeric" }, { type: "percentage" }]
        },
    ],
    [PromoActionType.CATEGORY_DISCOUNT]: [
        {
            name: "categoria",
            label: "Categoría",
            type: "select",
            options: categories.map((c) => ({ key: c, label: c })),
            validation: [{ type: "required" }]
        },
        {
            name: "cantidad",
            label: "Cantidad",
            type: "input",
            validation: [{ type: "required" }, { type: "numeric" }]
        },
        {
            name: "tipoDescuento",
            label: "Tipo de descuento",
            type: "select",
            options: Object.entries(DiscountTypeLabels).map(([k, v]) => ({ key: k, label: v })),
            validation: [{ type: "required" }]
        },
        {
            name: "valorDescuento",
            label: "Valor de descuento",
            type: "input",
            validation: [{ type: "required" }, { type: "numeric" }, { type: "percentage" }]
        },
    ],

});

export const validatePromoFields = (selectedButton: PromoButtonType, tempValues: TempValues, categories: string[]): FieldErrors => {
    const registry = createPromoModalRegistry(categories);
    const errors: FieldErrors = {};
    const fields = registry[selectedButton] || [];

    fields.forEach(field => {
        const value = tempValues[field.name];

        if (field.validation) {
            field.validation.forEach(rule => {
                const validator = validationRules[rule.type];
                if (validator) {
                    const error = validator(value, field, tempValues, rule.params);
                    if (error && !errors[field.name]) {
                        errors[field.name] = error;
                    }
                }
            });
        }
    });

    if (selectedButton === PromoConditionType.BUY_PURCHASABLE || selectedButton === PromoConditionType.BUY_CATEGORY) {
        const hasCantidad = tempValues.cantidad !== undefined && tempValues.cantidad !== null && tempValues.cantidad !== "";
        const hasGastoMinimo = tempValues.gastoMinimo !== undefined && tempValues.gastoMinimo !== null && tempValues.gastoMinimo !== "";

        if (!hasCantidad && !hasGastoMinimo) {
            errors.cantidad = "Debe ingresar al menos cantidad o gasto mínimo";
            errors.gastoMinimo = "Debe ingresar al menos cantidad o gasto mínimo";
        }
    }

    return errors;
};