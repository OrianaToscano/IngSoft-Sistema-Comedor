import type React from "react"
import {useEffect, useRef, useState} from "react"

import {usePurchasableMenu} from "@/services/PurchasableServices.ts"
import {Minus, Plus, X} from "lucide-react"

import type {Purchasable as Product} from "@/models/Purchasable.ts"

export interface ProductWithQuantity extends Product {
    quantity: number
}

interface ProductsAutocompleteProps {
    selectedProducts: ProductWithQuantity[]
    onSelectedProductsChange: (products: ProductWithQuantity[]) => void
    label: string
    placeholder?: string
}

export function ProductsAutocomplete({
                                         selectedProducts,
                                         onSelectedProductsChange,
                                         label,
                                         placeholder = "Buscar productos...",
                                     }: ProductsAutocompleteProps) {
    const [isOpen, setIsOpen] = useState(false)
    const [searchQuery, setSearchQuery] = useState("")
    const [highlightedIndex, setHighlightedIndex] = useState(0)
    const inputRef = useRef<HTMLInputElement>(null)
    const dropdownRef = useRef<HTMLDivElement>(null)

    const {data: allPurchasables, isLoading} = usePurchasableMenu()

    const products = allPurchasables?.filter(p => p.category !== 'COMBO') || []

    const filteredProducts = products?.filter((product) => !selectedProducts.some((selected) => selected.id === product.id) && (product.name.toLowerCase().includes(searchQuery.toLowerCase()) || product.id.toString().includes(searchQuery))) || []

    useEffect(() => {
        setHighlightedIndex(0)
    }, [searchQuery])

    useEffect(() => {
        const handleClickOutside = (event: MouseEvent) => {
            if (dropdownRef.current && !dropdownRef.current.contains(event.target as Node)) {
                setIsOpen(false)
            }
        }
        document.addEventListener("mousedown", handleClickOutside)
        return () => document.removeEventListener("mousedown", handleClickOutside)
    }, [])

    const handleKeyDown = (e: React.KeyboardEvent) => {
        if (!isOpen) {
            if (e.key === "ArrowDown") setIsOpen(true)
            return
        }

        switch (e.key) {
            case "ArrowDown":
                e.preventDefault()
                setHighlightedIndex((prev) => (prev < filteredProducts.length - 1 ? prev + 1 : prev))
                break
            case "ArrowUp":
                e.preventDefault()
                setHighlightedIndex((prev) => (prev > 0 ? prev - 1 : 0))
                break
            case "Enter":
                e.preventDefault()
                if (filteredProducts[highlightedIndex]) {
                    handleSelect(filteredProducts[highlightedIndex])
                }
                break
            case "Escape":
                setIsOpen(false)
                break
            case "Backspace":
                if (searchQuery === "" && selectedProducts.length > 0) {
                    handleRemove(selectedProducts[selectedProducts.length - 1])
                }
                break
        }
    }

    const handleRemove = (productToRemove: ProductWithQuantity) => {
        onSelectedProductsChange(selectedProducts.filter((product) => product.id !== productToRemove.id))
    }

    const handleSelect = (product: Product) => {
        const newProductWithQuantity: ProductWithQuantity = {
            ...product, quantity: 1,
        }
        onSelectedProductsChange([...selectedProducts, newProductWithQuantity])
        setSearchQuery("")
        setIsOpen(true)
        inputRef.current?.focus()
    }

    const handleQuantityChange = (productId: number, newQuantity: number) => {
        const safeQuantity = Math.max(0, newQuantity)

        const updatedProducts = selectedProducts.map((p) => {
            if (p.id === productId) {
                return {...p, quantity: safeQuantity}
            }
            return p
        })

        onSelectedProductsChange(updatedProducts)
    }

    const handleIncrement = (productId: number) => {
        const product = selectedProducts.find(p => p.id === productId)
        if (product) {
            handleQuantityChange(productId, product.quantity + 1)
        }
    }

    const handleDecrement = (productId: number) => {
        const product = selectedProducts.find(p => p.id === productId)
        if (product) {
            handleQuantityChange(productId, product.quantity - 1)
        }
    }

    return (<div className="relative" ref={dropdownRef}>
        <label className="block text-sm font-medium mb-1" htmlFor={label}>
            {label}
        </label>
        <div
            className="flex flex-wrap items-center gap-2 border border-gray-300 rounded-md p-2 w-full focus-within:ring-2 focus-within:ring-blue-500 transition-all">
            {selectedProducts.map((product) => (<div key={product.id}
                                                     className="flex items-center bg-gray-200 text-gray-800 text-sm font-medium px-2 py-1 rounded-full">
                <span>{product.name}</span>
                <div className="flex items-center space-x-1">
                    <button
                        type="button"
                        className="ml-2 text-gray-6 00 hover:text-gray-800"
                        onClick={() => handleDecrement(product.id)}
                        disabled={product.quantity <= 0}
                    >
                        <Minus size={14}/>
                    </button>

                    <input
                        type="number"
                        min="0"
                        className="w-8 appearance-none text-center bg-transparent border-0 p-0 text-gray-800 font-medium focus:ring-0"
                        value={product.quantity.toString()}
                        onChange={(e) => handleQuantityChange(product.id, Number.parseInt(e.target.value) || 0)}
                    />

                    <button
                        type="button"
                        className="ml-2 text-gray-600 hover:text-gray-800"
                        onClick={() => handleIncrement(product.id)}
                    >
                        <Plus size={14}/>
                    </button>
                </div>

                <button
                    type="button"
                    className="ml-2 text-gray-600 hover:text-gray-800"
                    onClick={() => handleRemove(product)}
                >
                    <X size={14}/>
                </button>
            </div>))}
            <input
                ref={inputRef}
                id={label}
                type="text"
                className="flex-grow bg-transparent outline-none text-gray-900 placeholder-gray-400"
                value={searchQuery}
                onChange={(e) => {
                    setSearchQuery(e.target.value)
                    setIsOpen(true)
                }}
                onFocus={() => setIsOpen(true)}
                onKeyDown={handleKeyDown}
                placeholder={placeholder}
                autoComplete="off"
            />
        </div>

        {isOpen && (<div
            className="absolute z-10 w-full mt-1 bg-gray-800 border border-gray-200 rounded-md shadow-lg max-h-60 overflow-auto">
            {isLoading ? (<div className="p-3 text-sm text-gray-300">Cargando
                productos...</div>) : filteredProducts.length === 0 ? (
                <div className="p-3 text-sm text-gray-300">No se encontraron productos.</div>) : (<>
                {filteredProducts.map((product, index) => (<div
                    key={product.id}
                    className={`p-3 cursor-pointer transition-colors ${index === highlightedIndex ? "bg-blue-700 text-white" : "hover:bg-gray-700 hover:text-white"}`}
                    onClick={() => handleSelect(product)}
                    onMouseEnter={() => setHighlightedIndex(index)}
                >
                    <div className="font-medium text-sm text-gray-300">{product.name}</div>
                    <div className="text-xs text-gray-300 mt-0.5">ID: {product.id}</div>
                </div>))}
            </>)}
        </div>)}
    </div>)
}
