import {Card, CardContent} from "@/components/ui/Card.tsx"
import {CommonLayout} from "@/components/CommonLayout/CommonLayout.tsx"
import {InfoBody, InfoSection, InfoTitle} from "@/components/InfoSection/InfoSection.tsx"

import AddComboForm from "@/components/form-components/MenuManagement/AddComboForm.tsx"
import AddProductForm from "@/components/form-components/MenuManagement/AddProductForm.tsx"
import RemovePurchasableForm from "@/components/form-components/MenuManagement/RemovePurchasableForm.tsx"
import UpdatePriceForm from "@/components/form-components/MenuManagement/UpdatePriceForm.tsx"

export const MenuManagementScreen = () => {
    return (<CommonLayout>
            <InfoSection>
                <InfoTitle>Gestión del menú</InfoTitle>
                <InfoBody>
                    Administra los productos y combos del menú del comedor. Agrega nuevos platos, actualiza los precios
                    y elimina aquellos que ya no estén disponibles.
                </InfoBody>
            </InfoSection>

            <section className="container mx-auto px-4 pb-16">
                <div className="space-y-8">
                    <div className="bg-clip-content bg-background">
                        <Card>
                            <CardContent className="pt-6">
                                <h3 className="text-xl font-semibold mb-2 text-pretty">Agregar combo</h3>
                                <p className="text-foreground/80 mb-4 leading-relaxed">
                                    Usa este formulario para registrar nuevos combos en el menú.
                                </p>
                                <AddComboForm/>
                            </CardContent>
                        </Card>
                    </div>
                    <div className="bg-clip-content bg-background">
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
                    <div className="bg-clip-content bg-background">
                        <Card>
                            <CardContent className="pt-6">
                                <h3 className="text-xl font-semibold mb-2 text-pretty">Eliminar combo o producto</h3>
                                <p className="text-foreground/80 mb-4 leading-relaxed">
                                    Usa este formulario para eliminar combos o productos obsoletos o no disponibles.
                                </p>
                                <RemovePurchasableForm/>
                            </CardContent>
                        </Card>
                    </div>
                    <div className="bg-clip-content bg-background">
                        <Card>
                            <CardContent className="pt-6">
                                <h3 className="text-xl font-semibold mb-2 text-pretty">Actualizar precio</h3>
                                <p className="text-foreground/80 mb-4 leading-relaxed">
                                    Ajusta los precios de los combos o productos existentes en el menú.
                                </p>
                                <UpdatePriceForm/>
                            </CardContent>
                        </Card>
                    </div>
                </div>
            </section>
    </CommonLayout>)
}
