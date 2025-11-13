import { Order } from "@/models/Order";
import { STATE_PENDING, STATE_PREPARING, STATE_COMPLETED } from "@/config/constants/order-state.ts";
import { ShoppingCart } from "lucide-react";

interface OrderActionsProps {
    order: Order;
    onUpdate?: (order: Order) => void;
    onCancel?: (order: Order) => void;
    onRestore?: (order: Order) => void;
    disabled?: boolean;
}

const ActionButton = ({onClick, disabled, variant, children}: {
    onClick: () => void;
    disabled: boolean;
    variant: 'primary' | 'secondary' | 'success' | 'danger';
    children: React.ReactNode;
}) => {
    const baseClasses = "px-3 py-1 rounded-md text-white font-medium text-xs disabled:opacity-50";
    const variantClasses = {
        primary: "bg-cyan-500/70 hover:bg-cyan-700",
        secondary: "bg-green-500/70 hover:bg-green-700",
        success: "bg-teal-500/70 hover:bg-teal-700",
        danger: "bg-muted text-foreground hover:bg-muted/70",
    };

    return (
        <button
            onClick={onClick}
            disabled={disabled}
            className={`${baseClasses} ${variantClasses[variant]}`}
        >
            {children}
        </button>
    );
};

export const OrderActions = ({ order, onUpdate, onCancel, onRestore, disabled = false }: OrderActionsProps) => {
    const getUpdateConfig = (state: string) => {
        switch (state) {
            case STATE_PENDING:
                return { label: "Aceptar", variant: "primary" as const };
            case STATE_PREPARING:
                return { label: "Completar", variant: "secondary" as const };
            case STATE_COMPLETED:
                return { label: "Entregar", variant: "success" as const };
            default:
                return null;
        }
    };

    const renderUpdateButton = () => {
        if (!onUpdate) return null;

        const config = getUpdateConfig(order.state);
        if (!config) return null;

        return (
            <ActionButton
                onClick={() => onUpdate(order)}
                disabled={disabled}
                variant={config.variant}
            >
                {disabled ? "..." : config.label}
            </ActionButton>
        );
    };

    const renderCancelButton = () => {
        if (!onCancel || order.state !== STATE_PENDING) return null;

        return (
            <ActionButton
                onClick={() => onCancel(order)}
                disabled={disabled}
                variant="danger"
            >
                Cancelar
            </ActionButton>
        );
    };

    const renderRestoreButton = () => {
        if (!onRestore) return null;

        return (
            <button
                onClick={() => onRestore(order)}
                className="p-2 rounded-md hover:bg-muted transition-colors"
                title="Restaurar al carrito"
            >
                <ShoppingCart className="w-4 h-4 text-foreground" />
            </button>
        );
    };

    return (
        <div className="flex items-center gap-2">
            {renderUpdateButton()}
            {renderCancelButton()}
            {renderRestoreButton()}
        </div>
    );
};