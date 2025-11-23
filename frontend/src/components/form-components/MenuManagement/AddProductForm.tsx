import type React from "react"
import {useState} from "react"

import type {IngredientWithQuantity} from "../AutoCompleteInputs/IngredientsAutocompletePill.tsx"
import {IngredientsAutocompletePill} from "../AutoCompleteInputs/IngredientsAutocompletePill.tsx"
import {useFormToasts} from "@/hooks/use-form-toasts"
import {useCreateProduct} from "@/services/PurchasableServices"
import {ProductInput, ProductInputSchema} from "@/models/Purchasable"
import {supabase} from "@/lib/supabase.ts";


interface Product {
    name: string
    description: string
    category: string
    price: string
    photoUrl: string
    photoFile: File | null
    ingredients: IngredientWithQuantity[]
}


const validateBusinessRules = (product: Product): string | null => {
    if (!product.photoFile) {
        return "Se debe subir una foto para el producto"
    }
    if (isNaN(Number.parseFloat(product.price)) || product.price.trim() === "") {
        return "Se debe ingresar un precio válido"
    }
    if (Number.parseFloat(product.price) < 0) {
        return "Se debe ingresar un precio positivo"
    }
    if (product.ingredients.length === 0) {
        return "Se debe agregar al menos un ingrediente al producto"
    }
    for (const ingredient of product.ingredients) {
        const quantity = Number(ingredient.quantity);
        if (isNaN(quantity) || quantity <= 0) {
            return `La cantidad para el ingrediente "${ingredient.name}" debe ser positiva`
        }
    }
    return null
}


const buildSchema = (product: Product): { payload: ProductInput | null, errorMessage: string | null } => {
    const rawPayload = {
        name: product.name,
        description: product.description,
        category: product.category,
        price: Number.parseFloat(product.price),
        photoUrl: product.photoUrl,
        ingredients: product.ingredients.map(ingredient => ({
            ingredientId: ingredient.id, neededAmount: Math.round(Number(ingredient.quantity))
        })),
    }
    const result = ProductInputSchema.safeParse(rawPayload)
    if (result.success) {
        return {payload: result.data, errorMessage: null}
    }
    const first = result.error.issues?.[0]
    return {payload: null, errorMessage: first?.message ?? "Error de formato de datos"}
}


export default function AddProductForm() {
    const [photoFile, setPhotoFile] = useState<File|null>(null);
    const [productName, setProductName] = useState("")
    const [productDescription, setProductDescription] = useState("")
    const [productCategory, setProductCategory] = useState("")
    const [price, setPrice] = useState("")
    const [ingredients, setIngredients] = useState<IngredientWithQuantity[]>([])
    const {showBusinessError, showSchemaError, showApiError, showSuccessToast} = useFormToasts()
    const create = useCreateProduct()

    const handlePhotoChange = (e: React.ChangeEvent<HTMLInputElement>) => {
        if (e.target.files && e.target.files[0]) {
            setPhotoFile(e.target.files[0])
        }
    }
    const uploadPhoto = async (file: File): Promise<string> => {
        const fileName = `${Date.now()}_${file.name}`

        const { error: uploadError } = await supabase.storage
            .from("product-photos")
            .upload(fileName, file)
        if (uploadError) throw uploadError

        const { data } = supabase.storage.from("product-photos").getPublicUrl(fileName)
        return data.publicUrl
    }

    const resetForm = () => {
        setProductName("")
        setProductDescription("")
        setProductCategory("")
        setPrice("")
        setIngredients([])
    }

    const handleSubmit = async (e: React.FormEvent) => {
        e.preventDefault()

        const product: Product = {
            name: productName,
            description: productDescription,
            category: productCategory,
            price: price,
            photoUrl: "",
            photoFile: photoFile,
            ingredients: ingredients
        }

        const businessError = validateBusinessRules(product)
        if (businessError) {
            showBusinessError(businessError)
            return
        }

        product.photoUrl = await uploadPhoto(product.photoFile!)
        const {payload, errorMessage: schemaError} = buildSchema(product)
        if (schemaError) {
            showSchemaError(schemaError)
            return
        }

        create.mutate(payload!, {
            onSuccess: () => {
                showSuccessToast("Producto agregado con éxito", `${productName} fue agregado al menú`)
                resetForm()
            }, onError: (error) => {
                showApiError(error, "Error al agregar producto")
            }
        })
    }

    return (<form onSubmit={handleSubmit} className="space-y-4">
        <div>
            <label className="block text-sm font-medium mb-1" htmlFor="productName">Nombre</label>
            <input
                id="productName"
                type="text"
                className="border rounded-md p-2 w-full"
                value={productName}
                onChange={(e) => setProductName(e.target.value)}
                required
            />
        </div>

        <div>
            <label className="block text-sm font-medium mb-1" htmlFor="productDescription">Descripción</label>
            <input
                id="productDescription"
                type="text"
                className="border rounded-md p-2 w-full"
                value={productDescription}
                onChange={(e) => setProductDescription(e.target.value)}
                required
            />
        </div>

        <div>
            <label className="block text-sm font-medium mb-1" htmlFor="productCategory">Categoría</label>
            <input
                id="productCategory"
                type="text"
                className="border rounded-md p-2 w-full"
                value={productCategory}
                onChange={(e) => setProductCategory(e.target.value)}
                required
            />
        </div>

        <div>
            <label className="block text-sm font-medium mb-1" htmlFor="price">Precio</label>
            <input
                id="price"
                type="number"
                step="0.01"
                className="border rounded-md p-2 w-full"
                value={price}
                onChange={(e) => setPrice(e.target.value)}
                required
            />
        </div>

        <IngredientsAutocompletePill
            selectedIngredients={ingredients}
            onSelectedIngredientsChange={setIngredients}
            label="Ingredientes y cantidad necesaria"
            placeholder="Buscar y agregar ingredientes..."
        />

        <div>
            <label className="block mb-2 text-sm font-medium text-foreground">Foto del producto (no puede ser cambiada luego)</label>
            <input
                type="file"
                accept="image/*"
                onChange={handlePhotoChange}
                className="w-full"
                required
            />
        </div>

        <div>
            <button
                type="submit"
                className="bg-blue-600 text-white px-4 py-2 rounded-md hover:bg-blue-700 disabled:opacity-50 disabled:cursor-not-allowed"
                disabled={create.isPending || !productName || !price}
            >
                {create.isPending ? "Guardando..." : "Agregar producto"}
            </button>
        </div>
    </form>)
}
