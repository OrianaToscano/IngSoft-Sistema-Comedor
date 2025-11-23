import useEmblaCarousel from "embla-carousel-react";
import { useCallback } from "react";
import { Card, CardHeader, CardTitle, CardDescription } from "@/components/ui/Card";
import { ChevronLeft, ChevronRight } from "lucide-react";

export type Promo = {
    id: number;
    name: string;
    description: string;
    active: boolean;
};

type Props = {
    promos: Promo[];
};

export const PromotionCarousel = ({ promos }: Props) => {
    const [emblaRef, emblaApi] = useEmblaCarousel({
        align: "start",
        loop: promos.length > 1,
        skipSnaps: false,
        dragFree: false,
        containScroll: "trimSnaps",
        duration: 20,
    });

    const scrollPrev = useCallback(() => {
        emblaApi?.scrollPrev();
    }, [emblaApi]);

    const scrollNext = useCallback(() => {
        emblaApi?.scrollNext();
    }, [emblaApi]);

    if (promos.length === 0) return null;

    return (
        <section className="container mx-auto px-4 mb-12">
            <div className="mb-4 p-4 bg-linear-to-r/srgb from-background/100 to-background/000">
                <h2 className="text-2xl font-bold text-pretty flex items-center gap-3 text-emerald-600">
                    ¡Promociones disponibles!
                </h2>
                <text className="text-foreground/80 leading-relaxed font-light">Aprovechá estas promos imperdibles para cuidar tu bolsillo</text>
            </div>

            <div className="flex items-center gap-2">
                <button
                    onClick={scrollPrev}
                    className="flex-shrink-0 p-2 rounded-full transition hover:bg-white/10 text-white"
                >
                    <ChevronLeft className="w-6 h-6" />
                </button>

                <div ref={emblaRef} className="overflow-hidden flex-1">
                    <div className="flex">
                        {promos.map((promo) => (
                            <div
                                key={promo.id}
                                className="flex-shrink-0 min-w-0 px-3"
                                style={{
                                    // Ancho flexible basado en la cantidad de items visibles
                                    width: `${100 / Math.min(promos.length, 4)}%`
                                }}
                            >
                                <Card
                                    variant="promo"
                                    className="
                                        rounded-xl
                                        h-full
                                        shadow-sm hover:shadow-md
                                        transition
                                        flex flex-col
                                        w-full
                                    "
                                >
                                    <CardHeader className="flex-1">
                                        <CardTitle className="text-lg font-semibold text-white text-pretty">
                                            {promo.name}
                                        </CardTitle>
                                        <CardDescription className="text-white/80">
                                            {promo.description}
                                        </CardDescription>
                                    </CardHeader>
                                </Card>
                            </div>
                        ))}
                    </div>
                </div>

                <button
                    onClick={scrollNext}
                    className="flex-shrink-0 p-2 rounded-full transition hover:bg-white/10 text-white"
                >
                    <ChevronRight className="w-6 h-6" />
                </button>
            </div>
        </section>
    );
};