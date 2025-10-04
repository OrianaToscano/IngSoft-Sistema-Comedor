import type React from "react"
import {useState} from "react"

export default function UpdatePriceForm() {
    const [productId, setProductId] = useState("")
    const [newPrice, setNewPrice] = useState("")

    const handleSubmit = (e: React.FormEvent) => {
        e.preventDefault()

        console.log("Update price for product:", {productId, newPrice})
        setProductId("")
        setNewPrice("")
    }

    return (<form onSubmit={handleSubmit} className="space-y-4">
        <div>
            <label className="block text-sm font-medium mb-1" htmlFor="updateProductId">ID del producto</label>
            <input
                id="updateProductId"
                type="text"
                className="border rounded-md p-2 w-full"
                value={productId}
                onChange={(e) => setProductId(e.target.value)}
                required
            />
        </div>

        <div>
            <label className="block text-sm font-medium mb-1" htmlFor="newPrice">Precio</label>
            <input
                id="newPrice"
                type="number"
                step="0.01"
                className="border rounded-md p-2 w-full"
                value={newPrice}
                onChange={(e) => setNewPrice(e.target.value)}
                required
            />
        </div>

        <button type="submit" className="bg-blue-600 text-white px-4 py-2 rounded-md hover:bg-blue-700">
            Actualizar precio
        </button>
    </form>)
}
