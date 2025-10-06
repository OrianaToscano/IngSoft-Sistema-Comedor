import {Card, CardContent, CardDescription, CardHeader, CardTitle} from "@/components/ui/Card"
import {Badge} from "@/components/ui/Badge"

import {Purchasable} from "@/models/Purchasable";

type Props = {
    item: Purchasable;
}

export const MenuCard = ({item}: Props) => {
    return (
        <Card>
            <CardHeader>
                <div className="flex items-start justify-between gap-2 mb-2">
                    <Badge
                        variant={item.available ? "success" : "destructive"}>
                        {item.available ? "Disponible" : "Agotado"}
                    </Badge>
                </div>
                <CardTitle className="text-lg text-pretty">{item.name}</CardTitle>
                <CardDescription
                    className="text-sm leading-relaxed">{item.description}</CardDescription>
            </CardHeader>

            <CardContent>
                <div className="flex items-center justify-between gap-3">
                    <span className="text-3xl font-bold text-primary">
                        ${item.price.toLocaleString("es-AR")}
                    </span>
                    <button
                        disabled={!item.available}
                        className={`px-4 py-2 rounded-md text-sm font-medium transition-colors ${
                            item.available
                                ? "bg-primary text-primary-foreground hover:bg-primary/90"
                                : "bg-muted text-muted-foreground cursor-not-allowed"}`}>
                        {item.available ? "Agregar al carrito" : "No disponible"}
                    </button>
                </div>
            </CardContent>
        </Card>
    )
}
