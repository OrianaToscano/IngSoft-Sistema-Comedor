"use client"

import { ShoppingCart } from "lucide-react"
import { useCart } from "@/contexts/CartContext"

export const CartIcon = () => {
    const { getTotalItems, openCart } = useCart()
    const totalItems = getTotalItems()

    return (
        <button
            onClick={openCart}
            className="relative p-2 rounded-md hover:bg-accent transition-colors"
            aria-label="Abrir carrito"
        >
            <ShoppingCart className="w-5 h-5 text-foreground" />
            {totalItems > 0 && (
                <span className="absolute -top-1 -right-1 bg-primary text-primary-foreground text-xs font-bold rounded-full w-5 h-5 flex items-center justify-center">
          {totalItems}
        </span>
            )}
        </button>
    )
}
