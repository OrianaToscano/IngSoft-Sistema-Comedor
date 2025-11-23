import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/Card.tsx"
import { Badge } from "@/components/ui/Badge.tsx"
import { AmountCounter } from "@/components/ui/AmountCounter.tsx"
import { Button } from "@/components/ui/Button.tsx"
import type { Purchasable } from "@/models/Purchasable.ts"
import { useCart } from "@/contexts/CartContext.tsx"
import {useToken} from "@/contexts/TokenContext.tsx"

type Props = {
    item: Purchasable
}

export const MenuCard = ({ item }: Props) => {
    const { addItem, items } = useCart()
    const [tokenState] = useToken()

    const cartItem = items.find((i) => i.purchasable.id === item.id)
    const currentQuantity = cartItem?.quantity || 0
    const isLoggedIn = tokenState.state === "LOGGED_IN"

    return (
        <Card className="flex flex-row h-full">
            <div className="w-32 h-full flex-shrink-0">
                <img
                    src={item.photoUrl}
                    alt={item.name}
                    className="w-full h-full object-cover rounded-l-lg"
                />
            </div>

            <div className="flex-1 flex flex-col min-w-0">
                <CardHeader className="flex-1 pb-4">
                    <div className="flex items-start justify-between gap-2 mb-2">
                        <Badge variant={item.available ? "success" : "destructive"}>
                            {item.available ? "Disponible" : "Agotado"}
                        </Badge>
                    </div>
                    <CardTitle className="text-lg text-pretty">{item.name}</CardTitle>
                    <CardDescription className="text-sm leading-relaxed">
                        {item.description}
                    </CardDescription>
                </CardHeader>

                <CardContent className="pt-0 mt-auto">
                    <div className="flex items-center justify-between gap-3">
                        <span className="text-3xl font-bold text-primary">${item.price.toLocaleString("es-AR")}</span>

                        {item.available ? (
                            currentQuantity === 0 ? (
                                <Button
                                    onClick={() => addItem(item)}
                                    hidden={!isLoggedIn}
                                    className="flex-shrink-0"
                                >
                                    Agregar
                                </Button>
                            ) : (
                                isLoggedIn ? <AmountCounter item={item}/> : null
                            )
                        ) : (
                            <Button disabled variant={'disabled'} className="flex-shrink-0">
                                No disponible
                            </Button>
                        )}
                    </div>
                </CardContent>
            </div>
        </Card>
    )
}