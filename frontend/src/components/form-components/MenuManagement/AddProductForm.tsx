import type React from "react"
import {useState} from "react"

export default function AddProductForm() {
    const [productName, setProductName] = useState("")
    const [price, setPrice] = useState("")
    const [ingredients, setIngredients] = useState("")

    const handleSubmit = (e: React.FormEvent) => {
        e.preventDefault()

        console.log("New product:", {productName, price})
        setProductName("")
        setPrice("")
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

        <div>
            <label className="block text-sm font-medium mb-1" htmlFor="ingredients">Ingredientes</label>
            <input
                id="ingredients"
                type="text"
                className="border rounded-md p-2 w-full"
                value={ingredients}
                onChange={(e) => setIngredients(e.target.value)}
                required
            />
        </div>

        <button type="submit" className="bg-blue-600 text-white px-4 py-2 rounded-md hover:bg-blue-700">
            Agregar producto
        </button>
    </form>)
}
