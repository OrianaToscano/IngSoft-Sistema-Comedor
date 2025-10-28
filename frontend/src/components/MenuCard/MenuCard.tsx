import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/Card"
import { Badge } from "@/components/ui/Badge"
import { Minus, Plus } from "lucide-react"
import type { Purchasable } from "@/models/Purchasable"
import { useCart } from "@/contexts/CartContext"
import {useToken} from "@/services/TokenContext"


type Props = {
    item: Purchasable
}

export const MenuCard = ({ item }: Props) => {
    const { addItem, items, updateQuantity } = useCart()
    const [tokenState] = useToken();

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
        <Card>
            <CardHeader>
                <div className="flex items-start justify-between gap-2 mb-2">
                    <Badge variant={item.available ? "success" : "destructive"}>
                        {item.available ? "Disponible" : "Agotado"}
                    </Badge>
                </div>
                <CardTitle className="text-lg text-pretty">{item.name}</CardTitle>
                <CardDescription className="text-sm leading-relaxed">{item.description}</CardDescription>
            </CardHeader>

            <CardContent>
                <div className="flex items-center justify-between gap-3">
                    <span className="text-3xl font-bold text-primary">${item.price.toLocaleString("es-AR")}</span>

                    {item.available ? (
                        currentQuantity === 0 ? (
                            <button
                                onClick={handleAdd}
                                className="px-4 py-2 rounded-md text-sm font-medium transition-colors bg-primary text-primary-foreground hover:bg-primary/90"
                                hidden={tokenState.state === "LOGGED_OUT"}>
                                Agregar
                            </button>
                        ) : (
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
                                    className="p-2 rounded-md bg-secondary hover:bg-secondary/80 transition-colors"
                                    aria-label="Aumentar cantidad">
                                    <Plus className="w-4 h-4" />
                                </button>
                            </div>
                        )
                    ) : (
                        <button
                            disabled
                            className="px-4 py-2 rounded-md text-sm font-medium bg-muted text-muted-foreground cursor-not-allowed"
                        >
                            No disponible
                        </button>
                    )}
                </div>
            </CardContent>
        </Card>
    )
}
