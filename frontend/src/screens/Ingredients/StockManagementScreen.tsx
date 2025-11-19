import {Card, CardContent} from "@/components/ui/Card.tsx"
import {CommonLayout} from "@/components/CommonLayout/CommonLayout.tsx"
import {InfoBody, InfoSection, InfoTitle} from "@/components/InfoSection/InfoSection.tsx"

import AddIngredientForm from "@/components/form-components/StockManagement/AddIngredientForm.tsx"
import RemoveIngredientForm from "@/components/form-components/StockManagement/RemoveIngredientForm.tsx"
import UpdateStockForm from "@/components/form-components/StockManagement/UpdateStockForm.tsx"

export const StockManagementScreen = () => {
    return (<CommonLayout>
            <InfoSection>
                <InfoTitle>Gestión del inventario</InfoTitle>
                <InfoBody>
                    Administra los ingredientes del inventario del comedor. Agrega nuevos ingredientes y elimina
                    aquellos que ya no estén disponibles.
                </InfoBody>
            </InfoSection>

            <section className="container mx-auto px-4 pb-16">
                <div className="space-y-8">
                    <div className="bg-clip-content bg-background">
                        <Card>
                            <CardContent className="pt-6">
                                <h3 className="text-xl font-semibold mb-2 text-pretty">Agregar ingrediente</h3>
                                <p className="text-foreground/80 mb-4 leading-relaxed">
                                    Usa este formulario para registrar nuevos ingredientes en el inventario.
                                </p>
                                <AddIngredientForm/>
                            </CardContent>
                        </Card>
                    </div>
                    <div className="bg-clip-content bg-background">
                        <Card>
                            <CardContent className="pt-6">
                                <h3 className="text-xl font-semibold mb-2 text-pretty">Eliminar ingrediente</h3>
                                <p className="text-foreground/80 mb-4 leading-relaxed">
                                    Usa este formulario para eliminar ingredientes obsoletos o no disponibles.
                                </p>
                                <RemoveIngredientForm/>
                            </CardContent>
                        </Card>
                    </div>
                    <div className="bg-clip-content bg-background">
                        <Card>
                            <CardContent className="pt-6">
                                <h3 className="text-xl font-semibold mb-2 text-pretty">Actualizar stock</h3>
                                <p className="text-foreground/80 mb-4 leading-relaxed">
                                    Usa este formulario para actualizar el stock de los ingredientes existentes en el
                                    inventario.
                                </p>
                                <UpdateStockForm/>
                            </CardContent>
                        </Card>
                    </div>
                </div>
            </section>
    </CommonLayout>)
}
