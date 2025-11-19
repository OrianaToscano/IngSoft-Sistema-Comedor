import React from "react";
import { Button } from "@/components/ui/Button";
import { PromoButtonType } from "@/config/constants/promo-elements.ts";

interface PromoKeyboardProps {
    title: string;
    buttons: PromoButtonType[];
    variant: "rule" | "reward";
    onClick: (label: PromoButtonType) => void;
}

export const PromoKeyboard: React.FC<PromoKeyboardProps> = ({
                                                                title,
                                                                buttons,
                                                                variant,
                                                                onClick
                                                            }) => {
    return (
        <div>
            <h3 className="text-lg font-medium mb-3 text-foreground">{title}</h3>
            <div className="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-4 gap-3">
                {buttons.map((label) => (
                    <Button
                        key={label}
                        variant={variant}
                        onClick={() => onClick(label)}
                        className="py-3 px-4 rounded-xl text-sm font-medium w-full h-auto text-center"
                    >
                        {label}
                    </Button>
                ))}
            </div>
        </div>
    );
};