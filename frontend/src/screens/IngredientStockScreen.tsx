import {useState} from "react"
import {InfoBody, InfoSection, InfoTitle} from "@/components/InfoSection/InfoSection";
import {Table, TableHeader} from "@/components/ui/Table";
import {CommonLayout} from "@/components/CommonLayout/CommonLayout";
import {IngredientRow, IngredientAmount} from "@/components/IngrdientInfo/IngredientInfo.tsx";
import {LoadingInfo} from "@/components/LoadingInfo/LoadingInfo.tsx";

import {useIngredientStock} from "@/services/IngredientsServices.ts";


export const IngredientStockScreen = () => {
    const ingredientsData = useIngredientStock();

    const [searchTerm, setSearchTerm] = useState("")

    const filteredIngredients = ingredientsData.data?.filter(
        (ingredient) =>
            ingredient.name.toLowerCase().includes(searchTerm.toLowerCase()) ||
            searchTerm.includes(ingredient.id.toString()),
    )

    let tableContent;
    if (filteredIngredients?.length == 0){
        tableContent =  <tr><td colSpan={6} className='px-6 py-4 text-sm font-mono text-muted-foreground text-center'>
                            No se encontraron resultados
                        </td></tr>
    }else{
        tableContent =  filteredIngredients?.map((ingredient) => (
                            <IngredientRow ingredient={ingredient}/>
                        ))
    }


    return (
        <CommonLayout>
            <InfoSection>
                <InfoTitle>Control de Stock de Ingredientes</InfoTitle>
                <InfoBody>
                    Monitoreo en tiempo real del inventario de ingredientes. Mantén el control de los productos
                    disponibles y recibe alertas cuando el stock esté bajo.
                </InfoBody>
            </InfoSection>

            <IngredientAmount ingredients={ingredientsData.data}/>

            <section className="container mx-auto px-4 pb-6">
                <div className="relative">
                    <svg
                        className="absolute left-3 top-1/2 -translate-y-1/2 w-5 h-5 text-muted-foreground"
                        fill="none"
                        stroke="currentColor"
                        viewBox="0 0 24 24"
                    >
                        <path
                            strokeLinecap="round"
                            strokeLinejoin="round"
                            strokeWidth={2}
                            d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z"
                        />
                    </svg>
                    <input
                        type="text"
                        placeholder="Buscar por nombre o ID..."
                        value={searchTerm}
                        onChange={(e) => setSearchTerm(e.target.value)}
                        className="w-full pl-10 pr-4 py-3 bg-card border border-border rounded-lg text-foreground placeholder-muted-foreground focus:outline-none focus:ring-2 focus:ring-primary focus:border-transparent"
                    />
                </div>
            </section>

            {ingredientsData.isLoading ? (
                <LoadingInfo text={"Obteniendo el stock"}/>
            ) : (
                <Table>
                    <TableHeader columns={["ID", "Nombre", "Stock Actual", "Stock Minimo", "Unidad", "Estado"]}/>
                    <tbody className="divide-y divide-border">
                        {tableContent}
                    </tbody>
                </Table>
            )}

        </CommonLayout>
    )
}


