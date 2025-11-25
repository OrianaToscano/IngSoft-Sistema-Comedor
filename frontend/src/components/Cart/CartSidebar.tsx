import { X, Trash2 } from "lucide-react"
import { createPortal } from "react-dom"
import { useCart } from "@/contexts/CartContext"
import { AmountCounter } from "@/components/ui/AmountCounter"
import { Button } from "@/components/ui/Button"
import { useState } from "react"
import { PaymentMethod } from "@/config/constants/payment-methods"
import PaymentModal from "@/components/Cart/PaymentModal"
import PaymentSelector from "@/components/Cart/PaymentSelector"

export const CartSidebar = () => {
    const { items, removeItem, getTotalPrice, isCartOpen, closeCart } = useCart()
    const [selectedPayment, setSelectedPayment] = useState<PaymentMethod | null>(null)
    const [isPromoOpen, setIsPromoOpen] = useState(false)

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
                                        <AmountCounter item={item.purchasable} />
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

                            <div className="space-y-3">
                                <PaymentSelector value={selectedPayment} onChange={setSelectedPayment} required />
                                <Button
                                    className="w-full"
                                    onClick={() => setIsPromoOpen(true)}
                                    disabled={!selectedPayment}
                                >
                                    Continuar con la compra
                                </Button>
                            </div>
                        </div>
                    )}
                </div>
            </div>

            <PaymentModal
                isOpen={isPromoOpen}
                onClose={() => setIsPromoOpen(false)}
                paymentMethod={selectedPayment ?? PaymentMethod.CASH}
            />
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