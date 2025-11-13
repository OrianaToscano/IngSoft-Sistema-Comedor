import React from "react";
import type { BasePromoPayload } from "@/models/PromoBuild/PromoPayloads";
import { Button } from "@/components/ui/Button";
import {PromoButtonType, PromoConditionType} from "@/config/constants/promo-elements.ts";

interface PromoCardProps {
    tipo: PromoButtonType;
    payload: BasePromoPayload;
    variant: "rule" | "reward";
    onDelete: () => void;
    purchasableNameById: (id: number | null | undefined) => string;
    purchasablePriceById: (id: number | null | undefined) => number | null;
}

export const PromoCard: React.FC<PromoCardProps> = ({tipo, payload, variant, onDelete, purchasableNameById, purchasablePriceById}) => {
    const variantStyles = {
        rule: "bg-blue-500/10 text-blue-300 border border-blue-500/20",
        reward: "bg-green-500/10 text-green-300 border border-green-500/20",
    };

    const styles = variantStyles[variant];


    const getPriceInfo = (): string => {
        if (tipo === PromoConditionType.BUY_PURCHASABLE && 'purchasableId' in payload) {
            const price = purchasablePriceById((payload as { purchasableId: number | null }).purchasableId);
            if (price !== null) {
                return ` •  $${price.toFixed(2)} c/u`;
            }
        }
        return '';
    };

    const priceInfo = getPriceInfo();

    return (
        <div className={`relative rounded-lg px-4 py-2 border ${styles}`}>
            <Button
                variant="iconGhost"
                onClick={onDelete}
                className="absolute right-2 top-2 w-6 h-6 rounded-full"
            >
                ×
            </Button>
            <div>{tipo}</div>
            <div className="text-white text-sm mt-1 whitespace-pre-wrap">
                {payload.toReadable(purchasableNameById).split("\n").map((line, idx) => (
                    <div key={idx}>
                        {line}
                        <span className="text-muted-foreground"> {idx === 0 && priceInfo && ` ${priceInfo}`}</span>
                    </div>
                ))}
            </div>
        </div>
    );
};