import type React from "react"
import { createContext, useContext, useState, useCallback } from "react"
import type { Purchasable } from "@/models/Purchasable"

export interface CartItem {
    purchasable: Purchasable
    quantity: number
}

interface CartContextType {
    items: CartItem[]
    addItem: (purchasable: Purchasable) => void
    removeItem: (purchasableId: number) => void
    updateQuantity: (purchasableId: number, quantity: number) => void
    clearCart: () => void
    getTotalPrice: () => number
    getTotalItems: () => number
    isCartOpen: boolean
    openCart: () => void
    closeCart: () => void
}

const CartContext = createContext<CartContextType | undefined>(undefined)

export const CartProvider: React.FC<React.PropsWithChildren> = ({ children }) => {
    const [items, setItems] = useState<CartItem[]>([])
    const [isCartOpen, setIsCartOpen] = useState(false)

    const addItem = useCallback((purchasable: Purchasable) => {
        setItems((prev) => {
            const existing = prev.find((item) => item.purchasable.id === purchasable.id)
            if (existing) {
                return prev.map((item) =>
                    item.purchasable.id === purchasable.id ? { ...item, quantity: item.quantity + 1 } : item,
                )
            }
            return [...prev, { purchasable, quantity: 1 }]
        })
    }, [])

    const removeItem = useCallback((purchasableId: number) => {
        setItems((prev) => prev.filter((item) => item.purchasable.id !== purchasableId))
    }, [])

    const updateQuantity = useCallback(
        (purchasableId: number, quantity: number) => {
            if (quantity <= 0) {
                removeItem(purchasableId)
                return
            }
            setItems((prev) => prev.map((item) => (item.purchasable.id === purchasableId ? { ...item, quantity } : item)))
        },
        [removeItem],
    )

    const clearCart = useCallback(() => {
        setItems([])
    }, [])

    const getTotalPrice = useCallback(() => {
        return items.reduce((total, item) => total + item.purchasable.price * item.quantity, 0)
    }, [items])

    const getTotalItems = useCallback(() => {
        return items.reduce((total, item) => total + item.quantity, 0)
    }, [items])

    const openCart = useCallback(() => setIsCartOpen(true), [])

    const closeCart = useCallback(() => setIsCartOpen(false), [])

    return (
        <CartContext.Provider
            value={{
                items,
                addItem,
                removeItem,
                updateQuantity,
                clearCart,
                getTotalPrice,
                getTotalItems,
                isCartOpen,
                openCart,
                closeCart,
            }}
        >
            {children}
        </CartContext.Provider>
    )
}

// eslint-disable-next-line react-refresh/only-export-components
export const useCart = () => {
    const context = useContext(CartContext)
    if (!context) {
        throw new Error("useCart must be used within a CartProvider")
    }
    return context
}


