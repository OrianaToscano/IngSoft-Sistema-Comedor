import { PromoButtonType, CONDITION_BUTTONS, ACTION_BUTTONS} from "@/config/constants/promo-elements.ts";
import { InfoSection, InfoTitle, InfoBody } from "@/components/InfoSection/InfoSection";
import {Card, CardHeader, CardTitle, CardContent, CollapsibleCard, CollapsibleCardHeader} from "@/components/ui/Card";
import { Button } from "@/components/ui/Button";
import { CommonLayout } from "@/components/CommonLayout/CommonLayout";
import { PromoModal } from "@/components/Promos/PromoModal";
import { PromoList } from "@/components/Promos/PromoList";
import { PromoKeyboard } from "@/components/Promos/PromoKeyboard";
import {usePromosManagement} from "@/hooks/use-promo-management.ts";
import {useState} from "react";


export const PromosManagementScreen = () => {
    const { rules, rewards, isModalOpen, selectedButton, tempValues, errors, promoTitle, promoDescription, categories, create,
            setPromoTitle, setPromoDescription, setRules, setRewards, handleChange, openModal, closeModal, handleSave, handleValidate,
            handleSendPromo, buildPreviewJson, purchasableNameById, purchasablePriceById
    } = usePromosManagement();
    const [isPreviewOpen, setIsPreviewOpen] = useState(false);

    return (
        <CommonLayout>
            <InfoSection>
                <InfoTitle>Configuración de Promociones</InfoTitle>
                <InfoBody>
                    Diseña promociones que se aplicarán automáticamente según las compras y comportamientos de los usuarios.
                    Combiná reglas y beneficios para crear descuentos, regalos o ventajas especiales.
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

                <section className="mb-6">
                    <CollapsibleCard>
                        <CollapsibleCardHeader
                            isOpen={isPreviewOpen}
                            onClick={() => setIsPreviewOpen(!isPreviewOpen)}
                            className="p-3"
                        >
                            <h3 className="text-sm font-medium text-white">Vista previa (JSON que se enviará)</h3>
                        </CollapsibleCardHeader>
                        {isPreviewOpen && (
                            <CardContent className="p-3">
                            <pre className="text-sm text-foreground overflow-auto whitespace-pre-wrap max-h-96">
                                {JSON.stringify(buildPreviewJson(), null, 2)}
                            </pre>
                            </CardContent>
                        )}
                    </CollapsibleCard>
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
        </CommonLayout>
    );
}