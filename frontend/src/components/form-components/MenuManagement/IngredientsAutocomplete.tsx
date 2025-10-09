import type React from "react"
import {useEffect, useRef, useState} from "react"
import {useIngredientStock} from "@/services/IngredientsServices"
import type {Ingredient} from "@/models/Ingredient"
import {Minus, Plus, X} from "lucide-react"

export interface IngredientWithQuantity extends Ingredient {
    quantity: number
}

interface IngredientsAutocompleteProps {
    selectedIngredients: IngredientWithQuantity[]
    onSelectedIngredientsChange: (ingredients: IngredientWithQuantity[]) => void
    label: string
    placeholder?: string
}

export function IngredientsAutocomplete({
                                            selectedIngredients,
                                            onSelectedIngredientsChange,
                                            label,
                                            placeholder = "Buscar ingredientes...",
                                        }: IngredientsAutocompleteProps) {
    const [isOpen, setIsOpen] = useState(false)
    const [searchQuery, setSearchQuery] = useState("")
    const [highlightedIndex, setHighlightedIndex] = useState(0)
    const inputRef = useRef<HTMLInputElement>(null)
    const dropdownRef = useRef<HTMLDivElement>(null)

    const {data: ingredients, isLoading} = useIngredientStock()

    const filteredIngredients = ingredients?.filter((ingredient) => !selectedIngredients.some((selected) => selected.id === ingredient.id) && (ingredient.name.toLowerCase().includes(searchQuery.toLowerCase()) || ingredient.id.toString().includes(searchQuery))) || []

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
                setHighlightedIndex((prev) => (prev < filteredIngredients.length - 1 ? prev + 1 : prev))
                break
            case "ArrowUp":
                e.preventDefault()
                setHighlightedIndex((prev) => (prev > 0 ? prev - 1 : 0))
                break
            case "Enter":
                e.preventDefault()
                if (filteredIngredients[highlightedIndex]) {
                    handleSelect(filteredIngredients[highlightedIndex])
                }
                break
            case "Escape":
                setIsOpen(false)
                break
            case "Backspace":
                if (searchQuery === "" && selectedIngredients.length > 0) {
                    handleRemove(selectedIngredients[selectedIngredients.length - 1])
                }
                break
        }
    }

    const handleRemove = (ingredientToRemove: IngredientWithQuantity) => {
        onSelectedIngredientsChange(selectedIngredients.filter((ingredient) => ingredient.id !== ingredientToRemove.id))
    }

    const handleSelect = (ingredient: Ingredient) => {
        const newIngredientWithQuantity: IngredientWithQuantity = {
            ...ingredient, quantity: 1,
        }
        onSelectedIngredientsChange([...selectedIngredients, newIngredientWithQuantity])
        setSearchQuery("")
        setIsOpen(true)
        inputRef.current?.focus()
    }

    const handleQuantityChange = (ingredientId: number, newQuantity: number) => {
        const safeQuantity = Math.max(0, newQuantity)

        const updatedIngredients = selectedIngredients.map((ing) => {
            if (ing.id === ingredientId) {
                return {...ing, quantity: safeQuantity}
            }
            return ing
        })

        onSelectedIngredientsChange(updatedIngredients)
    }

    const handleIncrement = (ingredientId: number) => {
        const ingredient = selectedIngredients.find(ing => ing.id === ingredientId)
        if (ingredient) {
            handleQuantityChange(ingredientId, ingredient.quantity + 1)
        }
    }

    const handleDecrement = (ingredientId: number) => {
        const ingredient = selectedIngredients.find(ing => ing.id === ingredientId)
        if (ingredient) {
            handleQuantityChange(ingredientId, ingredient.quantity - 1)
        }
    }

    return (<div className="relative" ref={dropdownRef}>
        <label className="block text-sm font-medium mb-1" htmlFor={label}>
            {label}
        </label>
        <div
            className="flex flex-wrap items-center gap-2 border border-gray-300 rounded-md p-2 w-full focus-within:ring-2 focus-within:ring-blue-500 transition-all">
            {selectedIngredients.map((ingredient) => (<div key={ingredient.id}
                                                           className="flex items-center bg-gray-200 text-gray-800 text-sm font-medium px-2 py-1 rounded-full">
                <span>{ingredient.name}</span>
                <div className="flex items-center space-x-1">
                    <button
                        type="button"
                        className="ml-2 text-gray-6 00 hover:text-gray-800"
                        onClick={() => handleDecrement(ingredient.id)}
                        disabled={ingredient.quantity <= 0}
                    >
                        <Minus size={14}/>
                    </button>

                    <input
                        type="number"
                        min="0"
                        className="w-8 appearance-none text-center bg-transparent border-0 p-0 text-gray-800 font-medium focus:ring-0"
                        value={ingredient.quantity.toString()}
                        onChange={(e) => handleQuantityChange(ingredient.id, Number.parseInt(e.target.value) || 0)}
                    />

                    <button
                        type="button"
                        className="ml-2 text-gray-600 hover:text-gray-800"
                        onClick={() => handleIncrement(ingredient.id)}
                    >
                        <Plus size={14}/>
                    </button>
                </div>

                <button
                    type="button"
                    className="ml-2 text-gray-600 hover:text-gray-800"
                    onClick={() => handleRemove(ingredient)}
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
                ingredientes...</div>) : filteredIngredients.length === 0 ? (
                <div className="p-3 text-sm text-gray-300">No se encontraron ingredientes.</div>) : (<>
                {filteredIngredients.map((ingredient, index) => (<div
                    key={ingredient.id}
                    className={`p-3 cursor-pointer transition-colors ${index === highlightedIndex ? "bg-blue-700 text-white" : "hover:bg-gray-700 hover:text-white"}`}
                    onClick={() => handleSelect(ingredient)}
                    onMouseEnter={() => setHighlightedIndex(index)}

                >
                    <div className="font-medium text-sm text-gray-300">{ingredient.name}</div>
                    <div className="text-xs text-gray-300 mt-0.5">ID: {ingredient.id}</div>
                </div>))}
            </>)}
        </div>)}
    </div>)
}
