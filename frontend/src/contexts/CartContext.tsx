import type React from "react"
import {createContext, useCallback, useContext, useEffect, useState} from "react"
import type {Purchasable} from "@/models/Purchasable"
import {getUsernameFromToken, useToken} from "@/contexts/TokenContext.tsx"

export interface CartItem {
    purchasable: Purchasable
    quantity: number
}

interface CartContextType {
    items: CartItem[]
    addItem: (purchasable: Purchasable) => void
    removeItem: (purchasableId: number) => void
    updateQuantity: (purchasableId: number, quantity: number) => void
    removeUnavailableItems: (outOfStockItems: {id:number, name:string, amount:number}[]) => void
    restoreCart: (items: {id:number, name:string, amount:number}[], allProducts: Purchasable[]) => void
    clearCart: () => void
    getTotalPrice: () => number
    getTotalItems: () => number
    isCartOpen: boolean
    openCart: () => void
    closeCart: () => void
}

const CartContext = createContext<CartContextType | undefined>(undefined)

const getCartKey = (username: string) => `cart_${username}`

export const CartProvider: React.FC<React.PropsWithChildren> = ({ children }) => {
    const [tokenState] = useToken()
    const [items, setItems] = useState<CartItem[]>([])
    const [isCartOpen, setIsCartOpen] = useState(false)

    useEffect(() => {
        const username = getUsernameFromToken()
        if (username) {
            const cartKey = getCartKey(username)
            try {
                const storedCart = localStorage.getItem(cartKey)
                if (storedCart) {
                    setItems(JSON.parse(storedCart))
                } else {
                    setItems([])
                }
            } catch (error) {
                console.error("Error loading cart from localStorage", error)
                setItems([])
            }
        } else {
            setItems([])
        }
    }, [tokenState])

    useEffect(() => {
        const username = getUsernameFromToken()
        if (username) {
            const cartKey = getCartKey(username)
            try {
                localStorage.setItem(cartKey, JSON.stringify(items))
            } catch (error) {
                console.error("Error saving cart to localStorage", error)
            }
        }
    }, [items, tokenState])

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

    const removeUnavailableItems = useCallback((outOfStockItems: Array<{id: number, name:string, amount: number}>) => {
        setItems((prev) => {
            return prev
                .map((item) => {
                    const outOfStockItem = outOfStockItems.find(stockItem => stockItem.id === item.purchasable.id)
                    if (outOfStockItem) {
                        if (outOfStockItem.amount > 0 && outOfStockItem.amount < item.quantity) {
                            return {...item, quantity: outOfStockItem.amount}
                        } else if (outOfStockItem.amount === 0) {
                            return null
                        }
                    }
                    return item
                })
                .filter((item): item is CartItem => item !== null)
        })
    }, [])

    const restoreCart = useCallback((items: Array<{id: number, name: string, amount: number}>, allProducts: Purchasable[]) => {
        setItems((prev) => {
            const productsMap = new Map(allProducts.map(product => [product.id, product]))
            const updatedItems = [...prev]

            items.forEach(restoreItem => {
                const fullPurchasable = productsMap.get(restoreItem.id)

                if (fullPurchasable) {
                    const existingIndex = updatedItems.findIndex(item => item.purchasable.id === restoreItem.id)

                    if (existingIndex >= 0) {
                        updatedItems[existingIndex] = {
                            ...updatedItems[existingIndex],
                            quantity: updatedItems[existingIndex].quantity + restoreItem.amount
                        }
                    } else {
                        updatedItems.push({
                            purchasable: fullPurchasable,
                            quantity: restoreItem.amount
                        })
                    }
                }
            })
            return updatedItems
        })
    }, [])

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
                removeUnavailableItems,
                restoreCart,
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