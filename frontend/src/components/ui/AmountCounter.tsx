import {useCart} from "@/contexts/CartContext";
import {Purchasable} from "@/models/Purchasable"
import { Minus, Plus } from "lucide-react"

type Props = {
    item: Purchasable
}

export function AmountCounter({ item }: Props) {
    const { addItem, items, updateQuantity } = useCart()

    const cartItem = items.find((i) => i.purchasable.id === item.id)
    const currentQuantity = cartItem?.quantity || 0

    const handleAdd = () => {
        if (currentQuantity === 0) {
            addItem(item)
        } else {
            updateQuantity(item.id, currentQuantity + 1)
        }
    }

    const handleSubtract = () => {
        if (currentQuantity > 0) {
            updateQuantity(item.id, currentQuantity - 1)
        }
    }

    return (
        <div className="flex items-center gap-2">
            <button
                onClick={handleSubtract}
                className="p-2 rounded-md bg-secondary hover:bg-secondary/80 transition-colors"
                aria-label="Disminuir cantidad">
                <Minus className="w-4 h-4" />
            </button>
            <span className="w-8 text-center font-bold">{currentQuantity}</span>
            <button
                onClick={handleAdd}
                disabled={currentQuantity >= item.available}
                className="p-2 rounded-md bg-secondary hover:bg-secondary/80 transition-colors"
                aria-label="Aumentar cantidad">
                <Plus className="w-4 h-4" />
            </button>
        </div>
    )
}