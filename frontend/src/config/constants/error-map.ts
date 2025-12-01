import {STATE_PENDING, STATE_PREPARING, STATE_DELIVERED, STATE_COMPLETED, STATE_CANCELED} from "@/config/constants/order-state.ts";
import {OrderState} from "@/models/Order.ts";

const errorMessages: { [key: string]: string } = {
    // Order errors
    "Balance is not enough to pay order": "Saldo insuficiente para pagar el pedido",
    "Not enough stock to prepare the order": "No hay suficiente stock para preparar el pedido",
    "Employee requesting update did not accept this order": "Orden ya aceptada por otro empleado. No puede modificar una orden que no se haya asignado a sí mismo",
    "Order cannot be canceled at this state":"La orden no puede ser cancelada en su estado actual",

    // Management errors
    "Purchasable not found": "Producto no encontrado",
    "Stock must be equal or greater than zero.": "El stock debe ser igual o mayor a cero",
    "Cannot delete Ingredient because it is used in Products.": "No se puede eliminar el ingrediente porque está siendo usado en productos",
    "Cannot delete Product because it is used in Combos": "No se puede eliminar el producto porque está siendo usado en combos",
    "Price must be equal or greater than zero.": "El precio debe ser igual o mayor a cero",
    "Ingredient not found": "Ingrediente no encontrado",
    "Not enough Ingredient stock to make the requested Product.": "No hay suficiente stock de ingredientes para hacer el producto solicitado",
    "Cannot delete Purchasable because it is in use.": "No se puede eliminar el producto porque está en uso",
    "Cannot delete Purchasable because it does not exist.": "No se puede eliminar el producto porque no existe",

    // User errors
    "Invalid username or password supplied": "Usuario o contraseña inválidos",
    "Invalid refresh token supplied": "Token de actualización inválido",
    "User already exists": "El usuario ya existe",
    "Invalid or expired code": "Código inválido o expirado",
    "Cannot demote neither promote user": "No se puede degradar ni promover al usuario",
    "User not found": "Usuario no encontrado",
    "Invalid or expired token.": "Token inválido o expirado",
    "Not enough User credit to make the order.": "No hay suficiente crédito de usuario para realizar el pedido",

    // General errors
    "The parameters are invalid.": "Los parámetros son inválidos",
    "Invalid request body": "Cuerpo de la solicitud inválido",
    "Invalid arguments supplied: ": "Argumentos inválidos: ",
    "The requested resource was not found.": "El recurso solicitado no fue encontrado",
    "Invalid request parameters: ": "Parámetros de solicitud inválidos: ",
    "An error occurred while sending the email. Please try again later.": "Ocurrió un error al enviar el correo. Por favor, intente más tarde",

    // JWT errors
    "Unauthorized": "No autorizado",
    "Access Denied": "Acceso denegado",
    "Forbidden": "Prohibido",
    "Bad credentials": "Credenciales incorrectas",
    "Full authentication is required to access this resource": "Se requiere autenticación completa para acceder a este recurso",
    "Cannot convert access token to JSON": "No se puede convertir el token de acceso a JSON",
    "Invalid token": "Token inválido",
    "Token expired": "Token expirado",
    "JWT signature does not match locally computed signature": "La firma JWT no coincide",
    "401 UNAUTHORIZED": "No autorizado",
    "Access is denied": "Acceso denegado",
    "The request was denied because the URL was not normalized.": "La solicitud fue denegada porque la URL no estaba normalizada",
};

const stateTranslations: Record<OrderState, string> = {
    [STATE_CANCELED]: "CANCELADO",
    [STATE_PENDING]: "PENDIENTE",
    [STATE_PREPARING]: "EN PREPARACIÓN",
    [STATE_COMPLETED]: "COMPLETADO",
    [STATE_DELIVERED]: "ENTREGADO"
};

export const getErrorMessage = (backendError: string | undefined): string => {
    console.log(backendError)
    if (!backendError) {
        return "Error desconocido, por favor contactar a soporte";
    }

    const cleanError = backendError.trim();

    if (errorMessages[cleanError]) {
        return errorMessages[cleanError];
    }

    if (cleanError.startsWith("Invalid arguments supplied: ")) {
        const detail = cleanError.replace("Invalid arguments supplied: ", "");
        return `Argumentos inválidos: ${detail}`;
    }

    if (cleanError.startsWith("Invalid request parameters: ")) {
        const detail = cleanError.replace("Invalid request parameters: ", "");
        return `Parámetros de solicitud inválidos: ${detail}`;
    }

    if (cleanError.startsWith("Invalid order status: ")) {
        console.log("entre aca bien")
        console.log(cleanError)
        const state = cleanError.replace("Invalid order status: ", "");
        const upperState = state.toUpperCase();

        const translatedState = stateTranslations[upperState as OrderState] || state;
        return `Estado de pedido inválido: ${translatedState}`;
    }

    return "Error desconocido, por favor contactar a soporte";
};

export const translateOrderState = (state: OrderState): string => {
    return stateTranslations[state] || state;
};