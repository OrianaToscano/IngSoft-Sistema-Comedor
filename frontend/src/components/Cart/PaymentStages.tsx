import { PaymentMethod, PaymentMethodLabels } from "@/config/constants/payment-methods"
import { LoadingInfo} from "@/components/LoadingInfo/LoadingInfo.tsx";
import { X, ArrowLeft, Percent, ShoppingCart, CheckCircle, XCircle } from "lucide-react"
import {CheckoutFlowReturn} from "@/hooks/use-payment-flow.ts";
import {getErrorMessage} from "@/config/constants/error-map.ts";

interface UsePaymentStagesProps {
    checkout: CheckoutFlowReturn
    paymentMethod: PaymentMethod
    onClose: () => void
}

export const usePaymentStages = ({ checkout, paymentMethod, onClose }: UsePaymentStagesProps) => {
    const renderProgressIndicator = () => {
        return (
            <div className="flex items-center justify-center mb-10">
                <div className="flex items-center gap-8">
                    <div className={`w-8 h-8 rounded-full flex items-center justify-center ${
                        checkout.stage === 0 ? "bg-emerald-500" : "bg-emerald-300/50"
                    }`}>
                        <Percent className="w-4 h-4 text-white" />
                    </div>
                    <div className="w-40 h-0.5 bg-border" />
                    <div className={`w-8 h-8 rounded-full flex items-center justify-center ${
                        checkout.stage === 2 ? "bg-emerald-500" : "bg-emerald-300/50"
                    }`}>
                        <ShoppingCart className="w-4 h-4 text-white" />
                    </div>
                    <div className="w-40 h-0.5 bg-border" />
                    <div className="w-8 h-8 rounded-full flex items-center justify-center">
                        {checkout.stage !== 3 && (
                            <div className="w-8 h-8 rounded-full bg-emerald-300/50 flex items-center justify-center">
                                <CheckCircle className="w-4 h-4 text-white" />
                            </div>
                        )}
                        {checkout.stage === 3 && checkout.result.status === "success" && (
                            <div className="w-8 h-8 rounded-full bg-emerald-500 flex items-center justify-center">
                                <CheckCircle className="w-4 h-4 text-white" />
                            </div>
                        )}
                        {checkout.stage === 3 && checkout.result.status === "conflict" && (
                            <div className="w-8 h-8 rounded-full bg-red-600 flex items-center justify-center">
                                <XCircle className="w-4 h-4 text-white" />
                            </div>
                        )}
                        {checkout.stage === 3 && checkout.result.status === "error" && (
                            <div className="w-8 h-8 rounded-full bg-red-600 flex items-center justify-center">
                                <XCircle className="w-4 h-4 text-white" />
                            </div>
                        )}
                    </div>
                </div>
            </div>
        )
    }

    const renderStage0 = () => (
        <div className="w-full px-6" style={{ width: `25%` }}>
            <div className="h-full flex flex-col items-center text-center overflow-y-scroll">
                <h3 className="text-3xl font-bold mb-3">Selección de promociones</h3>
                <p className="text-lg text-foreground mb-6 max-w-2xl">
                    Estas son las promociones disponibles para su carrito. Seleccione las que prefiera en el orden de prioridad que desee aplicar.
                </p>
                <p className="text-sm text-muted-foreground mb-6">Medio de pago seleccionado: <strong>{PaymentMethodLabels[paymentMethod]}</strong></p>
                {checkout.validationError && <div className="text-sm text-destructive mb-4">{checkout.validationError}</div>}
                <div className="space-y-4 w-full max-w-3xl">
                    {checkout.isLoadingPromos ? (
                        <LoadingInfo text="Cargando promociones disponibles..." />
                    ) : (
                        checkout.availablePromos.length == 0 ? (
                            <div className='p-4 rounded-md border border-border bg-background'>
                                <div className="flex justify-center text-center">
                                    <div>
                                        <h4 className='font-semibold text-foreground'>No se encontraron promos</h4>
                                        <p className="text-xs text-muted-foreground">Ninguna de las promociones vigentes aplican a tu compra</p>
                                    </div>
                                </div>
                            </div>
                        ) : (
                            checkout.availablePromos.map((promo) => {
                                const order = checkout.getPromoOrder(promo)
                                const selected = order !== null
                                return (
                                    <div
                                        key={promo.id}
                                        onClick={() => checkout.togglePromo(promo)}
                                        className={`cursor-pointer p-4 rounded-md border transition-all duration-150 ${
                                            selected ? "border-emerald-500 bg-emerald-500/10 shadow-md" : "border-border bg-background hover:bg-muted/30"
                                        }`}
                                    >
                                        <div className="flex items-start justify-between">
                                            <div>
                                                <h4 className={`text-left font-semibold ${selected ? "text-emerald-500" : "text-foreground"}`}>{promo.name}</h4>
                                                <p className="text-xs text-muted-foreground">{promo.description}</p>
                                            </div>
                                            <div className="flex items-center gap-3">
                                                {order && <div className="w-6 h-6 rounded-full bg-emerald-500 text-white flex items-center justify-center text-xs font-bold">{order}</div>}
                                            </div>
                                        </div>
                                    </div>
                                )
                            })
                        )



                    )}
                </div>
            </div>
        </div>
    )

    const renderStage1 = () => (
        <div className="w-full px-6 flex items-center justify-center" style={{ width: `25%` }}>
            <div className="h-full flex items-center justify-center">
                <LoadingInfo text="Aplicando promociones..." />
            </div>
        </div>
    )

    const renderStage2 = () => (
        <div className="w-full px-6" style={{ width: `25%` }}>
            <div className="h-full flex flex-col items-center text-center overflow-y-scroll">
                <h3 className="text-3xl font-bold mb-3">Revisar carrito</h3>
                <p className="text-sm text-muted-foreground mb-4">
                    Medio de pago: <strong>{PaymentMethodLabels[paymentMethod]}</strong>
                </p>
                <p className="text-lg text-foreground mb-6 max-w-2xl">
                    Revise su pedido y confirme la aplicación de las promociones seleccionadas.
                </p>


                {checkout.appliedPromoResult ? (
                    <div className="space-y-6 w-full max-w-3xl">
                        <div className="bg-background p-4 rounded-md border border-border">
                            {checkout.appliedPromoResult.order.items.map((item) => {
                                const { isNew, quantityChanged, priceChanged } = checkout.getProductChanges(item)
                                return (
                                    <div key={item.purchasableDTO.id} className={`p-3 rounded-md`}>
                                        <div className="flex justify-between items-center">
                                            <div className="text-left flex-1">
                                                <div className="font-medium">
                                                    {item.purchasableDTO.name}
                                                    {isNew && <span className="ml-2 text-xs bg-green-100 text-green-800 px-2 py-1 rounded">Nuevo</span>}
                                                </div>
                                                <div className="text-sm text-muted-foreground">
                                                    {quantityChanged ? (
                                                        <span>
                                                        <span className="line-through">{item.originalAmount} u.</span>
                                                        <span> → {item.currentAmount} u.</span>
                                                    </span>
                                                    ) : (
                                                        <span>{item.currentAmount} unidad(es)</span>
                                                    )}
                                                </div>
                                            </div>
                                            <div className="font-semibold text-right">
                                                {priceChanged ? (
                                                    <div className="flex flex-col items-end">
                                                    <span className="line-through text-muted-foreground text-sm">
                                                        ${item.originalTotalPrice.toLocaleString("es-AR")}
                                                    </span>
                                                        <span className="text-green-600">
                                                        ${item.currentTotalPrice.toLocaleString("es-AR")}
                                                    </span>
                                                    </div>
                                                ) : (
                                                    <span>${item.currentTotalPrice.toLocaleString("es-AR")}</span>
                                                )}
                                            </div>
                                        </div>
                                    </div>
                                )
                            })}

                            <div className="border-t pt-4 space-y-2">
                                {checkout.getSavedMoney() > 0 ? (
                                    <>
                                        <div className="flex justify-between">
                                            <span className="text-muted-foreground">Total original:</span>
                                            <span className="line-through text-muted-foreground">
                                                ${checkout.appliedPromoResult.order.oldTotal.toLocaleString("es-AR")}
                                            </span>
                                        </div>
                                        <div className="flex justify-between font-bold text-lg">
                                            <span>Total con promociones:</span>
                                            <span className="text-green-600">
                                                ${checkout.appliedPromoResult.order.newTotal.toLocaleString("es-AR")}
                                            </span>
                                        </div>
                                        <div hidden={checkout.getSavedMoney() <= 0}
                                             className="text-sm text-muted-foreground text-right">
                                            Ahorraste: ${checkout.getSavedMoney().toLocaleString("es-AR")}
                                        </div>
                                    </>
                                ) : (
                                    <>
                                        <div className="flex justify-between font-bold text-lg">
                                            <span>Total:</span>
                                            <span>
                                                ${checkout.appliedPromoResult.order.newTotal.toLocaleString("es-AR")}
                                            </span>
                                        </div>
                                    </>
                                )}
                            </div>
                        </div>

                        {checkout.appliedPromoResult?.promosNotApplied && checkout.appliedPromoResult?.promosNotApplied.length > 0 && (
                            <div className="w-full max-w-3xl bg-background p-4 rounded-md border border-border">
                                <h4 className="text-lg font-semibold text-destructive mb-3 flex items-center gap-2">
                                    <XCircle className="w-5 h-5 text-destructive" />
                                    Promociones no aplicadas
                                </h4>
                                <div className="space-y-2">
                                    {checkout.appliedPromoResult.promosNotApplied.map((promo) => (
                                        <div
                                            key={promo.id}
                                            className="p-3 rounded-md border border-destructive/20 bg-background/80"
                                        >
                                            <div className="flex items-start justify-between">
                                                <div>
                                                    <h5 className="text-left font-medium text-foreground">{promo.name}</h5>
                                                    <p className="text-xs text-destructive mt-1">{promo.description}</p>
                                                </div>
                                            </div>
                                        </div>
                                    ))}
                                </div>
                            </div>
                        )}
                    </div>


                ) : (
                    <div className="bg-background p-4 rounded-md border border-border space-y-4 w-full max-w-3xl">
                        {checkout.items.map((it) => (
                            <div key={it.purchasable.id} className="flex justify-between">
                                <div>
                                    <div className="font-medium">{it.purchasable.name}</div>
                                    <div className="text-xs text-muted-foreground">{it.quantity} x ${it.purchasable.price.toLocaleString("es-AR")}</div>
                                </div>
                                <div className="font-semibold">-</div>
                            </div>
                        ))}
                        <div className="flex justify-between pt-2 border-t border-border">
                            <div className="font-medium">Total</div>
                            <div className="font-bold">${checkout.total.toLocaleString("es-AR")}</div>
                        </div>
                    </div>
                )}
            </div>
        </div>
    )

    const renderStage3 = () => (
        <div className="w-full px-6" style={{ width: `25%` }}>
            <div className="h-full flex flex-col items-center justify-center text-center gap-4">
                {checkout.result.status === "success" && (
                    <>
                        <h3 className="text-3xl font-bold">Pedido confirmado con éxito</h3>
                        <p className="max-w-xl">Tu orden fue procesada correctamente.</p>
                        <button onClick={() => {
                                checkout.confirmFinalSuccess();
                                onClose();}}
                            className="px-4 py-2 rounded-md bg-emerald-600 text-white font-medium">
                            Finalizar compra
                        </button>
                    </>
                )}
                {checkout.result.status === "conflict" && (
                    <>
                        <h3 className="text-3xl font-bold text-red-600">Stock actualizado</h3>
                        <p className="max-w-xl text-foreground">
                            Algunos productos no tenían stock suficiente y fueron eliminados de tu carrito.
                        </p>
                        {checkout.result.unavailable.length > 0 && (
                            <div className="bg-muted p-4 rounded-md border border-border max-w-md text-left w-full">
                                <p className="font-semibold mb-2">Productos afectados:</p>
                                <ul className="list-disc list-inside space-y-1">
                                    {checkout.result.unavailable.map((u) => (
                                        <li key={u.id} className="text-sm">{u.name}</li>
                                    ))}
                                </ul>
                            </div>
                        )}
                        <p className="max-w-xl text-muted-foreground">
                            El carrito ya fue actualizado según el stock disponible.
                        </p>
                        <button onClick={onClose} className="px-4 py-2 rounded-md bg-emerald-600 text-white font-medium">Revisar carrito</button>
                    </>
                )}
                {checkout.result.status === "error" && (
                    <>
                        <h3 className="text-3xl font-bold">Ocurrió un error al procesar tu orden</h3>
                        <p className="max-w-xl">Mensaje del servidor: {getErrorMessage(checkout.result.message)}</p>
                        <button onClick={onClose} className="px-4 py-2 rounded-md border">Cerrar</button>
                    </>
                )}
            </div>
        </div>
    )

    const renderNavigation = () => (
        <>
            <button onClick={onClose} className="absolute top-5 right-5 p-2 rounded-md hover:bg-accent transition-colors">
                <X className="w-5 h-5" />
            </button>

            <div className="mt-8 flex items-center justify-between">
                <div className="flex items-center gap-3">
                    {checkout.stage > 0 && checkout.stage !== 3 && (
                        <button
                            onClick={() => checkout.stage === 2 ? checkout.setStage(0) : checkout.setStage((checkout.stage - 1) as 0 | 1 | 2 | 3)}
                            className="flex items-center gap-2 px-3 py-2 rounded-md hover:bg-accent transition-colors"
                        >
                            <ArrowLeft className="w-4 h-4" />
                            <span>Volver</span>
                        </button>
                    )}
                </div>
                <div className="flex items-center gap-3">
                    {checkout.stage === 0 && (
                        <button
                            onClick={checkout.attemptAdvanceToLoader}
                            disabled={checkout.isLoadingPromos}
                            className="px-4 py-2 rounded-md bg-emerald-600 text-white font-medium disabled:opacity-60"
                        >
                            Siguiente
                        </button>
                    )}
                    {checkout.stage === 2 && (
                        <button
                            onClick={checkout.handleConfirmOrder}
                            disabled={checkout.isLoadingCreate}
                            className="px-4 py-2 rounded-md bg-emerald-600 text-white font-medium disabled:opacity-60"
                        >
                            {checkout.isLoadingCreate ? "Procesando orden..." : "Confirmar y pagar"}
                        </button>
                    )}
                </div>
            </div>
        </>
    )

    return {
        renderProgressIndicator,
        renderStage0,
        renderStage1,
        renderStage2,
        renderStage3,
        renderNavigation
    }
}