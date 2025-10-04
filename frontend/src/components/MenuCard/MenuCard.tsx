"use client"

import type {MenuItem} from "@/models/MenuItem"
import {Card, CardContent, CardFooter, CardHeader, CardTitle} from "@/components/ui/Card"
import {Badge} from "@/components/ui/Badge"
import {Button} from "@/components/ui/Button";

interface MenuCardProps {
    item: MenuItem
    onAddToCart: (item: MenuItem) => void
}

export function MenuCard({item, onAddToCart}: MenuCardProps) {
    return (
        <Card className="overflow-hidden hover:shadow-lg transition-shadow">
            <div className="aspect-video bg-slate-800 relative overflow-hidden">
                <div className="absolute top-2 right-2">
                    <Badge
                        variant={item.available ? "success" : "destructive"}>{item.available ? "Disponible" : "Agotado"}</Badge>
                </div>
            </div>

            <CardHeader>
                <div className="flex items-start justify-between gap-2">
                    <CardTitle className="text-lg">{item.name}</CardTitle>
                    <span className="text-xl font-bold text-teal-400 whitespace-nowrap">
            ${item.price.toLocaleString("es-AR")}
          </span>
                </div>
            </CardHeader>

            <CardContent>
                <p className="text-sm text-slate-400 line-clamp-2">{item.description}</p>
            </CardContent>

            <CardFooter>
                <Button onClick={() => onAddToCart(item)} disabled={!item.available} className="w-full">
                    {item.available ? "Agregar al carrito" : "No disponible"}
                </Button>
            </CardFooter>
        </Card>
    )
}
