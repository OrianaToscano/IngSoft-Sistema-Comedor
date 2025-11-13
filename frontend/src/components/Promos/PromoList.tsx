import React from "react";
import { Card, CardHeader, CardTitle, CardContent } from "@/components/ui/Card";
import { PromoCard } from "./PromoCard";
import type { BasePromoPayload } from "@/models/PromoBuild/PromoPayloads";
import { PromoButtonType } from "@/config/constants/promo-elements.ts";

interface PromoItem {
    tipo: PromoButtonType;
    payload: BasePromoPayload;
}

interface PromoListProps {
    title: string;
    description?: string;
    items: PromoItem[];
    variant: "rule" | "reward";
    emptyText?: string;
    onDelete: (index: number) => void;
    purchasableNameById: (id: number | null | undefined) => string;
    purchasablePriceById: (id: number | null | undefined) => number | null;
}

export const PromoList: React.FC<PromoListProps> = ({title, description, items, variant, emptyText, onDelete, purchasableNameById, purchasablePriceById
}) => {
    return (
        <Card>
            <CardHeader>
                <CardTitle className="text-lg text-foreground">{title}</CardTitle>
                {description && <p className="text-sm text-muted-foreground">{description}</p>}
            </CardHeader>
            <CardContent>
                {items.length === 0 ? (
                    <p className="text-sm text-muted-foreground">{emptyText ?? "Aún no agregaste ningún elemento."}</p>
                ) : (
                    <div className="space-y-2">
                        {items.map((item, index) => (
                            <PromoCard
                                key={index}
                                tipo={item.tipo}
                                payload={item.payload}
                                variant={variant}
                                onDelete={() => onDelete(index)}
                                purchasableNameById={purchasableNameById}
                                purchasablePriceById={purchasablePriceById}
                            />
                        ))}
                    </div>
                )}
            </CardContent>
        </Card>
    );
};