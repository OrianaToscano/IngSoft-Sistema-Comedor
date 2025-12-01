export enum Operator {
    AT_LEAST = "AT_LEAST",
    EXACTLY = "EXACTLY",
    AT_MOST = "AT_MOST",
}

export const OperatorLabels: Record<Operator, string> = {
    [Operator.AT_LEAST]: "Al menos",
    [Operator.EXACTLY]: "Exactamente",
    [Operator.AT_MOST]: "Como máximo",
}

export enum DiscountType {
    PERCENTAGE = "PERCENTAGE",
    FIXED = "FIXED",
}

export const DiscountTypeLabels: Record<DiscountType, string> = {
    [DiscountType.PERCENTAGE]: "Porcentaje",
    [DiscountType.FIXED]: "Fijo",
}

export enum TimeOperator {
    BEFORE = "BEFORE",
    AFTER = "AFTER"
}

export const TimeOperatorLabels: Record<TimeOperator, string> = {
    [TimeOperator.BEFORE]: "Hasta cierto horario",
    [TimeOperator.AFTER]: "Después de cierto horario"
}

export enum WeekDay {
    MON = "MONDAY",
    TUE = "TUESDAY",
    WED = "WEDNESDAY",
    THU = "THURSDAY",
    FRI = "FRIDAY",
    SAT = "SATURDAY",
    SUN = "SUNDAY",
}

export const WeekDayLabels: Record<WeekDay, string> = {
    [WeekDay.MON]: "Lunes",
    [WeekDay.TUE]: "Martes",
    [WeekDay.WED]: "Miércoles",
    [WeekDay.THU]: "Jueves",
    [WeekDay.FRI]: "Viernes",
    [WeekDay.SAT]: "Sábado",
    [WeekDay.SUN]: "Domingo",
}

export enum PromoType {
    BUY_PURCHASABLE = "BUY_PURCHASABLE",
    BUY_CATEGORY = "BUY_CATEGORY",
    SPENDS_TOTAL_PRICE = "SPENDS_TOTAL_PRICE",
    USER_ROLE = "USER_ROLE",
    DAY = "DAY",
    PAYMENT_METHOD = "PAYMENT_METHOD",
    USER_MAIL = "USER_MAIL",
    TIME = "TIME",
    ADD_PURCHASABLE = "ADD_PURCHASABLE",
    TOTAL_DISCOUNT = "TOTAL_DISCOUNT",
    PURCHASABLE_DISCOUNT = "PURCHASABLE_DISCOUNT",
    CATEGORY_DISCOUNT = "CATEGORY_DISCOUNT",
}

export enum PromoConditionType {
    BUY_PURCHASABLE = "Cuando compra un producto",
    BUY_CATEGORY = "Cuando compra una categoría",
    SPENDS_TOTAL_PRICE = "Cuando gasta un monto total",
    USER_ROLE = "Cuando el usuario tiene un rol",
    DAY = "Cuando es un día específico",
    PAYMENT_METHOD = "Cuando paga con un método",
    USER_MAIL = "Cuando el correo del usuario termina en",
    TIME = "Cuando es un horario específico"
}

export enum PromoActionType {
    ADD_PURCHASABLE = "Agregar un producto",
    TOTAL_DISCOUNT = "Descontar del total",
    PURCHASABLE_DISCOUNT = "Descontar de un producto",
    CATEGORY_DISCOUNT = "Descontar de una categoría",
}

export type PromoButtonType = PromoConditionType | PromoActionType;

export const CONDITION_BUTTONS: PromoConditionType[] = [
    PromoConditionType.BUY_PURCHASABLE,
    PromoConditionType.BUY_CATEGORY,
    PromoConditionType.SPENDS_TOTAL_PRICE,
    PromoConditionType.USER_ROLE,
    PromoConditionType.DAY,
    PromoConditionType.PAYMENT_METHOD,
    PromoConditionType.USER_MAIL,
    PromoConditionType.TIME,
];

export const ACTION_BUTTONS: PromoActionType[] = [
    PromoActionType.ADD_PURCHASABLE,
    PromoActionType.TOTAL_DISCOUNT,
    PromoActionType.PURCHASABLE_DISCOUNT,
    PromoActionType.CATEGORY_DISCOUNT,
];