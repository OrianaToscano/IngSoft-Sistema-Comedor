import type React from "react"
import {useState} from "react"

export default function RemoveProductForm() {
    const [productId, setProductId] = useState("")

    const handleSubmit = (e: React.FormEvent) => {
        e.preventDefault()

        console.log("Remove product with ID:", productId)
        setProductId("")
    }

    return (<form onSubmit={handleSubmit} className="space-y-4">
        <div>
            <label className="block text-sm font-medium mb-1" htmlFor="productId">ID del producto</label>
            <input
                id="productId"
                type="text"
                className="border rounded-md p-2 w-full"
                value={productId}
                onChange={(e) => setProductId(e.target.value)}
                required
            />
        </div>

        <button type="submit" className="bg-red-600 text-white px-4 py-2 rounded-md hover:bg-red-700">
            Eliminar producto
        </button>
    </form>)
}
