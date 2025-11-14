export enum PaymentMethod {
    FIUBA_CREDITS = "FIUBA_CREDITS",
    CASH = "CASH",
}

export const PaymentMethodLabels: Record<PaymentMethod, string> = {
    [PaymentMethod.FIUBA_CREDITS]: "Fiuba Créditos",
    [PaymentMethod.CASH]: "Efectivo",
}