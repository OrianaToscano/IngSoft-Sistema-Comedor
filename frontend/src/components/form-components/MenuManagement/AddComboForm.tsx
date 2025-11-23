import type React from "react"
import {useState} from "react"

import {ComboInput, ComboInputSchema} from "@/models/Purchasable"
import type {ProductWithQuantity} from "../AutoCompleteInputs/ProductsAutocomplete.tsx"
import {ProductsAutocomplete} from "../AutoCompleteInputs/ProductsAutocomplete.tsx"
import {useFormToasts} from "@/hooks/use-form-toasts"
import {useCreateCombo} from "@/services/PurchasableServices"
import {supabase} from "@/lib/supabase.ts";


interface Combo {
    name: string
    description: string
    category: string
    price: string
    photoUrl: string
    photoFile: File | null
    products: ProductWithQuantity[]
}


const validateBusinessRules = (combo: Combo): string | null => {
    if (!combo.photoFile) {
        return "Se debe subir una foto para el producto"
    }
    if (isNaN(Number.parseFloat(combo.price)) || combo.price.trim() === "") {
        return "Se debe ingresar un precio válido"
    }
    if (Number.parseFloat(combo.price) < 0) {
        return "Se debe ingresar un precio positivo"
    }
    if (combo.products.length === 0) {
        return "Se debe agregar al menos un producto al combo"
    }
    for (const product of combo.products) {
        const quantity = Number(product.quantity);
        if (isNaN(quantity) || quantity <= 0) {
            return `La cantidad para el producto "${product.name}" debe ser positiva`
        }
    }
    return null
}


const buildSchema = (combo: Combo): { payload: ComboInput | null, errorMessage: string | null } => {
    const rawPayload = {
        name: combo.name,
        description: combo.description,
        category: combo.category,
        price: Number.parseFloat(combo.price),
        photoUrl: combo.photoUrl,
        products: combo.products.map(product => ({
            productId: product.id, neededAmount: Math.round(Number(product.quantity))
        })),
    }
    const result = ComboInputSchema.safeParse(rawPayload)
    if (result.success) {
        return {payload: result.data, errorMessage: null}
    }
    const first = result.error.issues?.[0]
    return {payload: null, errorMessage: first?.message ?? "Error de formato de datos"}
}


export default function AddComboForm() {
    const [photoFile, setPhotoFile] = useState<File|null>(null);
    const [comboName, setComboName] = useState("")
    const [comboDescription, setComboDescription] = useState("")
    const [comboCategory, setComboCategory] = useState("")
    const [price, setPrice] = useState("")
    const [products, setProducts] = useState<ProductWithQuantity[]>([])
    const {showBusinessError, showSchemaError, showApiError, showSuccessToast} = useFormToasts()
    const create = useCreateCombo()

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
        setComboName("")
        setComboDescription("")
        setComboCategory("")
        setPrice("")
        setProducts([])
    }

    const handleSubmit = async (e: React.FormEvent) => {
        e.preventDefault()

        const combo: Combo = {
            name: comboName,
            description: comboDescription,
            category: comboCategory,
            price: price,
            photoUrl: "",
            photoFile: photoFile,
            products: products
        }

        const businessError = validateBusinessRules(combo)
        if (businessError) {
            showBusinessError(businessError)
            return
        }

        combo.photoUrl = await uploadPhoto(combo.photoFile!)
        const {payload, errorMessage: schemaError} = buildSchema(combo)
        if (schemaError) {
            showSchemaError(schemaError)
            return
        }

        create.mutate(payload!, {
            onSuccess: () => {
                showSuccessToast("Combo agregado con éxito", `${comboName} fue agregado al menú`)
                resetForm()
            }, onError: (error) => {
                showApiError(error, "Error al agregar el combo")
            }
        })
    }

    return (<form onSubmit={handleSubmit} className="space-y-4">
        <div>
            <label className="block text-sm font-medium mb-1" htmlFor="comboName">Nombre</label>
            <input
                id="comboName"
                type="text"
                className="border rounded-md p-2 w-full"
                value={comboName}
                onChange={(e) => setComboName(e.target.value)}
                required
            />
        </div>

        <div>
            <label className="block text-sm font-medium mb-1" htmlFor="comboDescription">Descripción</label>
            <input
                id="comboDescription"
                type="text"
                className="border rounded-md p-2 w-full"
                value={comboDescription}
                onChange={(e) => setComboDescription(e.target.value)}
                required
            />
        </div>

        <div>
            <label className="block text-sm font-medium mb-1" htmlFor="comboCategory">Categoría</label>
            <input
                id="comboCategory"
                type="text"
                className="border rounded-md p-2 w-full"
                value={comboCategory}
                onChange={(e) => setComboCategory(e.target.value)}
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

        <ProductsAutocomplete
            selectedProducts={products}
            onSelectedProductsChange={setProducts}
            label="Productos y cantidad necesaria"
            placeholder="Buscar y agregar productos..."
        />

        <div>
            <label className="block mb-2 text-sm font-medium text-foreground">Foto del combo (no puede ser cambiada luego)</label>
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
                disabled={create.isPending || !comboName || !price}
            >
                {create.isPending ? "Guardando..." : "Agregar combo"}
            </button>
        </div>
    </form>)
}
