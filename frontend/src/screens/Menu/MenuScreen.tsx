import { InfoBody, InfoSection, InfoTitle } from "@/components/InfoSection/InfoSection";
import { CommonLayout } from "@/components/CommonLayout/CommonLayout";
import { MenuCard } from "@/components/Menu/MenuCard";
import { LoadingInfo } from "@/components/LoadingInfo/LoadingInfo";
import { useCategories, usePurchasableMenu } from "@/services/PurchasableServices";
import {PromotionCarousel} from "@/components/Menu/PromotionCarousel.tsx";
import {useGetPromos} from "@/services/PromoServices.ts";

export const MenuScreen = () => {
    const purchasablesData = usePurchasableMenu();
    const promosData = useGetPromos();
    const categories = useCategories();

    return (
        <CommonLayout>
            <InfoSection>
                <InfoTitle>Bienvenido al Comedor Universitario</InfoTitle>
                <InfoBody>
                    Descubre nuestras opciones diarias preparadas con ingredientes frescos.
                    Todos los precios son accesibles para estudiantes. No necesitas estar
                    registrado para ver el menú.
                </InfoBody>
            </InfoSection>

            {purchasablesData.isLoading && promosData.isLoading ? (
                <LoadingInfo text={"Obteniendo los productos y promociones"} />
            ) : (
                <div>
                    <PromotionCarousel promos={promosData.data || []}></PromotionCarousel>

                    {categories.map((category) => (
                        <section
                            key={category}
                            className="container mx-auto px-4 pb-16"
                        >
                            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
                                <h2 className="text-2xl font-bold mb-6 text-pretty flex items-center gap-3">
                                    {category}
                                </h2>
                            </div>

                            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
                                {purchasablesData.data
                                    ?.filter((item) => item.category === category)
                                    .map((item) => (
                                        <div className="bg-clip-content bg-background">
                                            <MenuCard key={item.id} item={item} />
                                        </div>
                                    ))}
                            </div>
                        </section>
                    ))}
                </div>
            )}
        </CommonLayout>
    );
};
