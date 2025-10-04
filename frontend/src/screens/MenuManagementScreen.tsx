import {Card, CardContent} from "@/components/ui/Card"
import {CommonLayout} from "@/components/CommonLayout/CommonLayout"

import AddProductForm from "@/components/form-components/MenuManagement/AddProductForm"
import RemoveProductForm from "@/components/form-components/MenuManagement/RemoveProductForm"
import UpdatePriceForm from "@/components/form-components/MenuManagement/UpdatePriceForm"

export const MenuManagementScreen = () => {
    return (<CommonLayout>
        <main className="min-h-screen bg-background">
            <section className="container mx-auto px-4 py-8">
                <div
                    className="bg-gradient-to-r from-primary/20 to-accent/20 rounded-xl p-8 border border-primary/30">
                    <h2 className="text-2xl font-semibold mb-2 text-pretty">Gestión del menú</h2>
                    <p className="text-foreground/80 leading-relaxed max-w-2xl">
                        Administra los productos del menú del comedor. Agrega nuevos platos, actualiza los precios y
                        elimina productos que ya no estén disponibles.
                    </p>
                </div>
            </section>
            <section className="container mx-auto px-4 pb-16">
                <div className="space-y-8">
                    <div>
                        <Card>
                            <CardContent className="pt-6">
                                <h3 className="text-xl font-semibold mb-2 text-pretty">Agregar producto</h3>
                                <p className="text-foreground/80 mb-4 leading-relaxed">
                                    Usa este formulario para registrar nuevos productos en el menú.
                                </p>
                                <AddProductForm/>
                            </CardContent>
                        </Card>
                    </div>
                    <div>
                        <Card>
                            <CardContent className="pt-6">
                                <h3 className="text-xl font-semibold mb-2 text-pretty">Eliminar producto</h3>
                                <p className="text-foreground/80 mb-4 leading-relaxed">
                                    Usa este formulario para eliminar productos obsoletos o no disponibles.
                                </p>
                                <RemoveProductForm/>
                            </CardContent>
                        </Card>
                    </div>
                    <div>
                        <Card>
                            <CardContent className="pt-6">
                                <h3 className="text-xl font-semibold mb-2 text-pretty">Actualizar precio</h3>
                                <p className="text-foreground/80 mb-4 leading-relaxed">
                                    Ajusta los precios de los productos existentes en el menú.
                                </p>
                                <UpdatePriceForm/>
                            </CardContent>
                        </Card>
                    </div>
                </div>
            </section>
        </main>
    </CommonLayout>)
}
