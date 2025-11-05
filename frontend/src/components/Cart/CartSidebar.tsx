import { X, Trash2 } from "lucide-react"
import { createPortal } from "react-dom"
import { useCart, CartItem } from "@/contexts/CartContext"
import { useFormToasts } from "@/hooks/use-form-toasts"
import { AmountCounter } from "@/components/ui/AmountCounter"
import { Button } from "@/components/ui/Button"
import { OrderCreate, OrderCreateSchema } from "@/models/Order"
import { getUsernameFromToken } from "@/contexts/TokenContext.tsx"
import { useCreateOrder } from "@/services/OrderService"

interface Order{
    purchasables: CartItem[]
    total: number
    username: string | undefined
}

const validateBusinessRules = (order: Order): string | null => {
    if (order.total < 0) {
        return "El precio total de la compra debe ser mayor a 0"
    }
    if (order.purchasables.length === 0) {
        return "Se debe agregar al menos un producto al carrito"
    }
    for (const cartItem of order.purchasables) {
        const quantity = Number(cartItem.quantity);
        if (isNaN(quantity) || quantity <= 0) {
            return `La cantidad para el producto "${cartItem.purchasable.name}" debe ser positiva`
        }
    }
    return null
}

const buildSchema = (order: Order): { payload: OrderCreate | null, errorMessage: string | null } => {
     const rawPayload = {
        total: order.total,
        username: order.username,
        purchasables: order.purchasables.map(purchasable => ({
            id: purchasable.purchasable.id,
            name: purchasable.purchasable.name,
            amount: purchasable.quantity}))
    }

    const result = OrderCreateSchema.safeParse(rawPayload)
    if (result.success) {
        return {payload: result.data, errorMessage: null}
    }
    const first = result.error.issues?.[0]
    return {payload: null, errorMessage: first?.message ?? "Error de formato de datos"}
}

export const CartSidebar = () => {
    const { items, removeItem, getTotalPrice, isCartOpen, closeCart, clearCart, removeUnavailableItems } = useCart()
    const { showBusinessError, showSchemaError, showApiError, showSuccessToast, showErrorToast } = useFormToasts()
    const create = useCreateOrder()

    const handleSubmitOrder = () => {
        const username = getUsernameFromToken()
        const order: Order = { purchasables:items, total:getTotalPrice(), username:username}

        const businessError = validateBusinessRules(order)
        if (businessError) {
            showBusinessError(businessError)
            return
        }

        const {payload, errorMessage: schemaError} = buildSchema(order)
        if (schemaError) {
            showSchemaError(schemaError)
            return
        }

        create.mutate(payload!, {
            onSuccess: () => {
                closeCart()
                clearCart()
                showSuccessToast("Orden enviada con éxito", `La compra fue efectuada`)
            }, onError: (error) => {
                closeCart()
                const apiError = error as {
                    data?: {
                        message: string
                        success: boolean
                        filteredPurchasables: {id: number, name: string, amount: number}[]
                    }
                    status?: number
                    message: string
                }

                if( apiError.status === 409 ){
                    const unavailablePurchasables = apiError.data?.filteredPurchasables||[]
                    const unavailablePurchasablesNames = unavailablePurchasables.map(i => i.name)

                    removeUnavailableItems(unavailablePurchasables)
                    showErrorToast("Falta de stock en ciertos productos", `Los siguientes productos se eliminaron del carrito por falta de stock: ${unavailablePurchasablesNames}. Se actualizó el carrito según el stock disponible`)
                }else{
                    showApiError(error, "Error al completar orden")
                }
            }
        })
    }

    if (typeof document === "undefined") return null

    return createPortal(
        <>
            {isCartOpen && <div className="fixed inset-0 bg-black/50 z-[100] transition-opacity" onClick={closeCart} />}

            <div
                className={`fixed top-0 right-0 h-full w-full sm:w-96 bg-card border-l border-border z-[101] transform transition-transform duration-300 ease-in-out ${
                    isCartOpen ? "translate-x-0" : "translate-x-full"
                }`}
            >
                <div className="flex flex-col h-full">

                    <div className="flex items-center justify-between p-4 border-b border-border">
                        <h2 className="text-xl font-bold">Mi Pedido</h2>
                        <button
                            onClick={closeCart}
                            className="p-2 rounded-md hover:bg-accent transition-colors"
                            aria-label="Cerrar carrito"
                        >
                            <X className="w-5 h-5" />
                        </button>
                    </div>

                    <div className="flex-1 overflow-y-auto p-4">
                        {items.length === 0 ? (
                            <div className="flex flex-col items-center justify-center h-full text-muted-foreground">
                                <ShoppingCartIcon className="w-16 h-16 mb-4 opacity-50" />
                                <p className="text-center">Tu carrito está vacío</p>
                            </div>
                        ) : (
                            <div className="space-y-4">
                                {items.map((item) => (
                                    <div key={item.purchasable.id} className="bg-background rounded-lg p-4 border border-border">
                                        <div className="flex justify-between items-start mb-3">
                                            <div className="flex-1">
                                                <h3 className="font-semibold text-sm">{item.purchasable.name}</h3>
                                                <p className="text-xs text-muted-foreground mt-1">
                                                    ${item.purchasable.price.toLocaleString("es-AR")} c/u
                                                </p>
                                            </div>
                                            <button
                                                onClick={() => removeItem(item.purchasable.id)}
                                                className="p-1 rounded-md hover:bg-destructive/10 text-destructive transition-colors"
                                                aria-label="Eliminar producto"
                                            >
                                                <Trash2 className="w-4 h-4" />
                                            </button>
                                        </div>

                                        <AmountCounter item={item.purchasable}/>

                                    </div>
                                ))}
                            </div>
                        )}
                    </div>


                    {items.length > 0 && (
                        <div className="border-t border-border p-4 space-y-4">
                            <div className="flex justify-between items-center text-lg font-bold">
                                <span>Total:</span>
                                <span className="text-primary">${getTotalPrice().toLocaleString("es-AR")}</span>
                            </div>
                            <Button className={"w-full"} onClick={handleSubmitOrder}>Enviar Pedido</Button>
                        </div>
                    )}
                </div>
            </div>
        </>,
        document.body,
    )
}

function ShoppingCartIcon({ className }: { className?: string }) {
    return (
        <svg
            xmlns="http://www.w3.org/2000/svg"
            viewBox="0 0 24 24"
            fill="none"
            stroke="currentColor"
            strokeWidth="2"
            strokeLinecap="round"
            strokeLinejoin="round"
            className={className}
        >
            <circle cx="9" cy="21" r="1" />
            <circle cx="20" cy="21" r="1" />
            <path d="M1 1h4l2.68 13.39a2 2 0 0 0 2 1.61h9.72a2 2 0 0 0 2-1.61L23 6H6" />
        </svg>
    )
}
