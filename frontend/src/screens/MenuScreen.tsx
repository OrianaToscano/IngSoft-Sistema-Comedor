import {Card, CardContent, CardDescription, CardHeader, CardTitle} from "@/components/ui/Card"
import {Badge} from "@/components/ui/Badge"
import {CommonLayout} from "@/components/CommonLayout/CommonLayout";

import {MenuItem} from "@/models/MenuItem"


const menuItems: MenuItem[] = [
    // Desayunos
    {
        id: "1",
        name: "Café con Leche",
        description: "Café recién hecho con leche entera o descremada",
        price: 1.5,
        category: "Desayunos",
        available: true,
    },
    {
        id: "2",
        name: "Tostadas con Mantequilla",
        description: "Pan tostado con mantequilla y mermelada",
        price: 2.0,
        category: "Desayunos",
        available: true,
    },
    {
        id: "3",
        name: "Croissant",
        description: "Croissant de mantequilla recién horneado",
        price: 2.5,
        category: "Desayunos",
        available: true,
    },
    {
        id: "4",
        name: "Yogur con Granola",
        description: "Yogur natural con granola casera y frutas",
        price: 3.0,
        category: "Desayunos",
        available: true,
    },
    // Almuerzos
    {
        id: "5",
        name: "Menú del Día",
        description: "Primer plato, segundo plato, postre y bebida",
        price: 8.5,
        category: "Almuerzos",
        available: true,
    },
    {
        id: "6",
        name: "Ensalada César",
        description: "Lechuga, pollo, parmesano, crutones y salsa césar",
        price: 6.0,
        category: "Almuerzos",
        available: true,
    },
    {
        id: "7",
        name: "Pasta Carbonara",
        description: "Pasta con salsa carbonara, bacon y parmesano",
        price: 7.0,
        category: "Almuerzos",
        available: true,
    },
    {
        id: "8",
        name: "Hamburguesa Completa",
        description: "Hamburguesa con queso, lechuga, tomate y papas fritas",
        price: 7.5,
        category: "Almuerzos",
        available: true,
    },
    {
        id: "9",
        name: "Pizza Margarita",
        description: "Pizza con tomate, mozzarella y albahaca",
        price: 6.5,
        category: "Almuerzos",
        available: true,
    },
    // Bebidas
    {
        id: "10",
        name: "Agua Mineral",
        description: "Botella de agua mineral 500ml",
        price: 1.0,
        category: "Bebidas",
        available: true,
    },
    {
        id: "11",
        name: "Refresco",
        description: "Coca-Cola, Fanta o Sprite 330ml",
        price: 1.5,
        category: "Bebidas",
        available: true,
    },
    {
        id: "12",
        name: "Zumo Natural",
        description: "Zumo de naranja recién exprimido",
        price: 2.5,
        category: "Bebidas",
        available: true,
    },
    {
        id: "13",
        name: "Batido",
        description: "Batido de fresa, chocolate o vainilla",
        price: 3.0,
        category: "Bebidas",
        available: true,
    },
    // Postres
    {
        id: "14",
        name: "Tarta de Queso",
        description: "Porción de tarta de queso casera",
        price: 3.5,
        category: "Postres",
        available: true,
    },
    {
        id: "15",
        name: "Brownie",
        description: "Brownie de chocolate con nueces",
        price: 2.5,
        category: "Postres",
        available: true,
    },
    {
        id: "16",
        name: "Fruta del Día",
        description: "Selección de frutas frescas de temporada",
        price: 2.0,
        category: "Postres",
        available: true,
    },
    {
        id: "17",
        name: "Helado",
        description: "Dos bolas de helado a elegir",
        price: 2.5,
        category: "Postres",
        available: false,
    },
]

const categories = ["Desayunos", "Almuerzos", "Bebidas", "Postres"]

export const MenuScreen = () => {
    return (
        <CommonLayout>
            <main className="min-h-screen bg-background">
                {/* Hero Section */}
                <section className="container mx-auto px-4 py-8">
                    <div
                        className="bg-gradient-to-r from-primary/20 to-accent/20 rounded-xl p-8 border border-primary/30">
                        <h2 className="text-2xl font-semibold mb-2 text-pretty">Bienvenido al Comedor Universitario</h2>
                        <p className="text-foreground/80 leading-relaxed max-w-2xl">
                            Descubre nuestras opciones diarias preparadas con ingredientes frescos. Todos los precios
                            son accesibles
                            para estudiantes. No necesitas estar registrado para ver el menú.
                        </p>
                    </div>
                </section>

                {/* Menu Categories */}
                <section className="container mx-auto px-4 pb-16">
                    {categories.map((category) => {
                        const items = menuItems.filter((item) => item.category === category)

                        return (
                            <div key={category} className="mb-12">
                                <h2 className="text-2xl font-bold mb-6 text-pretty flex items-center gap-3">
                                    {category}
                                    <span className="text-sm font-normal text-muted-foreground">
                                        ({items.length} {items.length === 1 ? "opción" : "opciones"})
                                    </span>
                                </h2>

                                <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
                                    {items.map((item) => (
                                        <Card
                                            key={item.id}
                                            className={`transition-all hover:shadow-lg hover:border-primary/50 ${
                                                !item.available ? "opacity-60" : ""}`}>
                                            <CardHeader>
                                                <div className="flex items-start justify-between gap-2 mb-2">
                                                    {item.available ? (
                                                        <Badge variant="default" className="text-xs">
                                                            Disponible
                                                        </Badge>
                                                    ) : (
                                                        <Badge variant="destructive" className="text-xs">
                                                            Agotado
                                                        </Badge>
                                                    )}
                                                </div>
                                                <CardTitle className="text-lg text-pretty">{item.name}</CardTitle>
                                                <CardDescription
                                                    className="text-sm leading-relaxed">{item.description}</CardDescription>
                                            </CardHeader>
                                            <CardContent>
                                                <div className="flex items-center justify-between gap-3">
                                                    <span
                                                        className="text-3xl font-bold text-primary">${item.price.toFixed(2)}</span>
                                                    <button
                                                        disabled={!item.available}
                                                        className={`px-4 py-2 rounded-md text-sm font-medium transition-colors ${
                                                            item.available
                                                                ? "bg-primary text-primary-foreground hover:bg-primary/90"
                                                                : "bg-muted text-muted-foreground cursor-not-allowed"
                                                        }`}
                                                    >
                                                        {item.available ? "Agregar al carrito" : "No disponible"}
                                                    </button>
                                                </div>
                                            </CardContent>
                                        </Card>
                                    ))}
                                </div>
                            </div>
                        )
                    })}
                </section>
            </main>
        </CommonLayout>
    )
}
