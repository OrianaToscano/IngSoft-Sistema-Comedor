import { PromoButtonType, CONDITION_BUTTONS, ACTION_BUTTONS} from "@/config/constants/promo-elements.ts";
import { InfoSection, InfoTitle, InfoBody } from "@/components/InfoSection/InfoSection";
import { Card, CardHeader, CardTitle, CardContent } from "@/components/ui/Card";
import { Button } from "@/components/ui/Button";
import { CommonLayout } from "@/components/CommonLayout/CommonLayout";
import { PromoModal } from "@/components/Promos/PromoModal";
import { PromoList } from "@/components/Promos/PromoList";
import { PromoKeyboard } from "@/components/Promos/PromoKeyboard";
import {usePromosManagement} from "@/hooks/use-promo-management.ts";
import UpdatePromoStatusForm from "@/components/Promos/UpdatePromoStatusForm.tsx";

export const PromosManagementScreen = () => {
    const { rules, rewards, isModalOpen, selectedButton, tempValues, errors, promoTitle, promoDescription, categories, create,
            setPromoTitle, setPromoDescription, setRules, setRewards, handleChange, openModal, closeModal, handleSave, handleValidate,
            handleSendPromo, purchasableNameById, purchasablePriceById
    } = usePromosManagement();

    return (
        <CommonLayout>
            <InfoSection>
                <InfoTitle>Configuración de Promociones</InfoTitle>
                <InfoBody>
                    Diseña promociones que se aplicarán automáticamente según las compras y comportamientos de los usuarios.
                    Combiná reglas y beneficios para crear descuentos, regalos o ventajas especiales.
                    <br/>Para construir la promoción, hacé click en los botones azules y verdes de las secciones <span className="font-semibold">Agregar una regla</span> y <span className="font-semibold">Agregar un beneficio</span>
                    ; cada uno abrirá una pequeña pestaña para que configures esa regla/beneficio específico.
                    <br/>Se debe agregar tambien un titulo y descripción. Esto es lo que se le mostrará al usuario, por lo que debe definir de la manera más clara
                    posible la promoción que se está creando.
                </InfoBody>
            </InfoSection>

            <main className="container mx-auto px-4 pt-4 pb-10 space-y-10">
                <Card className="mb-6">
                    <CardHeader className="px-6 pt-6 pb-1 grid md:grid-cols-2 gap-6">
                        <div>
                            <CardTitle>
                                Título de la promoción
                            </CardTitle>
                        </div>
                        <div>
                            <CardTitle>
                                Descripción
                            </CardTitle>
                        </div>
                    </CardHeader>
                    <CardContent className="grid md:grid-cols-2 gap-6">
                        <div>
                            <input
                                type="text"
                                value={promoTitle}
                                onChange={(e) => setPromoTitle(e.target.value)}
                                placeholder="Ej: 2x1 en alfajores"
                                className="w-full px-3 py-2 rounded-md bg-background border border-input focus:border-ring focus:ring-1 focus:ring-ring outline-none text-foreground"
                            />
                        </div>
                        <div>
                            <input
                                type="text"
                                value={promoDescription}
                                onChange={(e) => setPromoDescription(e.target.value)}
                                placeholder="Ej: Con la compra de un alfajor, lleva otro gratis"
                                className="w-full px-3 py-2 rounded-md bg-background border border-input focus:border-ring focus:ring-1 focus:ring-ring outline-none text-foreground"
                            />
                        </div>
                    </CardContent>
                </Card>

                <section className="grid md:grid-cols-2 gap-6 mb-6">
                    <PromoList
                        title="Reglas"
                        description="Estas son las condiciones que deben cumplirse."
                        variant="rule"
                        items={rules}
                        emptyText="Aún no agregaste ninguna regla."
                        onDelete={(index: number) => setRules(prev => prev.filter((_, i) => i !== index))}
                        purchasableNameById={purchasableNameById}
                        purchasablePriceById={purchasablePriceById}
                    />
                    <PromoList
                        title="Beneficios"
                        description="Estas son las ventajas o descuentos que se aplicarán."
                        variant="reward"
                        items={rewards}
                        emptyText="Aún no agregaste ningún beneficio."
                        onDelete={(index: number) => setRewards(prev => prev.filter((_, i) => i !== index))}
                        purchasableNameById={purchasableNameById}
                        purchasablePriceById={purchasablePriceById}
                    />
                </section>

                <section className="space-y-8">
                    <PromoKeyboard
                        title="Agregar una regla"
                        buttons={CONDITION_BUTTONS}
                        variant="rule"
                        onClick={(label: PromoButtonType) => openModal("rule", label)}
                    />
                    <PromoKeyboard
                        title="Agregar un beneficio"
                        buttons={ACTION_BUTTONS}
                        variant="reward"
                        onClick={(label: PromoButtonType) => openModal("reward", label)}
                    />
                </section>

                <div className="flex justify-end mt-4">
                    <Button
                        onClick={handleSendPromo}
                        disabled={create.isPending}
                    >
                        {create.isPending ? "Creando promoción..." : "Crear promoción"}
                    </Button>
                </div>
            </main>

            {isModalOpen && selectedButton && (
                <PromoModal
                    selectedButton={selectedButton}
                    tempValues={tempValues}
                    errors={errors}
                    onClose={closeModal}
                    onSave={handleSave}
                    onChange={handleChange}
                    onValidate={handleValidate}
                    categories={categories}
                />
            )}

            <InfoSection>
                <InfoTitle>Activación y desactivación de Promociones</InfoTitle>
                <InfoBody>
                    Usa el siguiente formulario para activar y desactivar promociones. Las promociones desactivadas no serán mostradas a los usuarios, ni serán aplicadas a las ordenes.
                    Podes volver a activar una promoción que quitaste en cualquier momento.
                </InfoBody>
            </InfoSection>

            <section className="container mx-auto px-4 pb-16">
                <div className="space-y-8">
                    <div className="bg-clip-content bg-background">
                        <Card>
                            <CardContent className="pt-6">
                                <UpdatePromoStatusForm/>
                            </CardContent>
                        </Card>
                    </div>
                </div>
            </section>

        </CommonLayout>
    );
}