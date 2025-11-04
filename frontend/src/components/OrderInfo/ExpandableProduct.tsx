import { useState } from "react"

interface ExpandableProductsProps {
    purchasables: Array<{ id:number, name: string; amount: number }>
}

export const ExpandableProducts = ({purchasables}: ExpandableProductsProps) => {
    const [isExpanded, setIsExpanded] = useState(false);

    const productCount = purchasables.length;
    const shouldShowToggle = productCount > 1;

    return (
        <td className="px-6 py-4 text-sm">
            {isExpanded ? (
                <div>
                    {purchasables.map(item => (
                        <span className="block">{item.name} <span className="text-muted-foreground">x {item.amount}</span></span>
                    ))}
                    {shouldShowToggle && (
                        <button
                            onClick={() => setIsExpanded(false)}
                            className="text-xs text-muted-foreground underline mt-1"
                        >
                            Mostrar menos
                        </button>
                    )}
                </div>
            ) : (
                <div>
                    <span className="block">{purchasables[0].name} <span className="text-muted-foreground">x {purchasables[0].amount}</span></span>
                    {shouldShowToggle && (
                        <button
                            onClick={() => setIsExpanded(true)}
                            className="text-xs text-muted-foreground underline mt-1"
                        >
                            + {productCount - 1} producto{productCount - 1 !== 1 ? 's' : ''} más
                        </button>
                    )}
                </div>
            )}
        </td>
    )
}