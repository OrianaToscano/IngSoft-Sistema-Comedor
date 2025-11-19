import type React from "react"
import {useEffect, useRef, useState} from "react"

import {useIngredientStock} from "@/services/IngredientsServices.ts"
import type {Ingredient} from "@/models/Ingredient.ts"

interface IngredientAutocompleteProps {
    value: number | null
    onValueChange: (id: number | null, stock: number | null) => void
    label: string
    placeholder?: string
    showDetails?: boolean
}

export function IngredientAutocomplete({
                                           value,
                                           onValueChange,
                                           label,
                                           placeholder = "Buscar ingrediente...",
                                           showDetails = true,
                                       }: IngredientAutocompleteProps) {
    const [isOpen, setIsOpen] = useState(false)
    const [searchQuery, setSearchQuery] = useState("")
    const [highlightedIndex, setHighlightedIndex] = useState(0)
    const inputRef = useRef<HTMLInputElement>(null)
    const dropdownRef = useRef<HTMLDivElement>(null)

    const {data: ingredients, isLoading} = useIngredientStock()

    const selectedIngredient = ingredients?.find((p) => p.id === value)

    const filteredIngredients = ingredients?.filter((ingredient) => ingredient.name.toLowerCase().includes(searchQuery.toLowerCase()) || ingredient.id.toString().includes(searchQuery),) || []

    useEffect(() => {
        if (value === null) {
            setSearchQuery("")
        }
    }, [value])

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
            if (e.key === "ArrowDown" || e.key === "Enter") {
                setIsOpen(true)
                e.preventDefault()
            }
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
                e.preventDefault()
                setIsOpen(false)
                inputRef.current?.blur()
                break
            case "Backspace":
                if (value !== null) {
                    e.preventDefault()
                    onValueChange(null, null)
                    setSearchQuery("")
                    inputRef.current?.focus()
                }
                break
        }
    }

    const handleInputChange = (e: React.ChangeEvent<HTMLInputElement>) => {
        const newQuery = e.target.value
        setSearchQuery(newQuery)
        setIsOpen(true)
        if (value !== null) {
            onValueChange(null, null)
        }
        if (!newQuery) {
            onValueChange(null, null)
        }
    }

    const handleInputFocus = () => {
        setIsOpen(true)
    }

    const handleSelect = (ingredient: Ingredient) => {
        onValueChange(ingredient.id, ingredient.stock)
        setIsOpen(false)
        inputRef.current?.blur()
    }

    return (<div className="relative" ref={dropdownRef}>
        <label className="block text-sm font-medium mb-1" htmlFor={label}>
            {label}
        </label>
        <input
            ref={inputRef}
            id={label}
            type="text"
            className="border border-gray-300 rounded-md p-2 w-full text-foreground placeholder-gray-400 focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent transition-all"
            value={selectedIngredient && !isOpen ? selectedIngredient.name : searchQuery}
            onChange={handleInputChange}
            onFocus={handleInputFocus}
            onKeyDown={handleKeyDown}
            placeholder={placeholder}
            autoComplete="off"
        />

        {isOpen && (<div
            className="absolute z-10 w-full mt-1 bg-gray-800 border border-gray-200 rounded-md shadow-lg max-h-60 overflow-auto">
            {isLoading ? (<div className="p-3 text-sm text-gray-300">Cargando
                ingredientes...</div>) : filteredIngredients.length === 0 ? (
                <div className="p-3 text-sm text-gray-300">No se encontraron
                    ingredientes</div>) : (filteredIngredients.map((ingredient, index) => (<div
                key={ingredient.id}
                className={`p-3 cursor-pointer transition-colors ${index === highlightedIndex ? "bg-blue-700 text-white" : "hover:bg-gray-700 hover:text-white"}`}
                onClick={() => handleSelect(ingredient)}
                onMouseEnter={() => setHighlightedIndex(index)}
            >
                <div className="font-medium text-sm text-gray-300">{ingredient.name}</div>
                <div className="text-xs text-gray-300 mt-0.5">
                    ID: {ingredient.id} •
                    Stock: {ingredient.stock} •
                    Unidad: {ingredient.unit} •
                    Stock mínimo: {ingredient.minimumStock}
                </div>
            </div>)))}
        </div>)}

        {showDetails && selectedIngredient && !isOpen && (
            <div className="mt-2 p-3 bg-card rounded-md border border-border">
                <div className="text-sm s   pace-y-1">
                    <div className="flex justify-between">
                        <span className="font-medium text-muted-foreground">Stock:</span>
                        <span className="font-semibold text-foreground">{selectedIngredient.stock}</span>
                    </div>
                    <div className="flex justify-between">
                        <span className="font-medium text-muted-foreground">Unidad:</span>
                        <span className="text-foreground">{selectedIngredient.unit}</span>
                    </div>
                    <div className="flex justify-between">
                        <span className="font-medium text-muted-foreground">Stock mínimo:</span>
                        <span className="text-foreground">{selectedIngredient.minimumStock}</span>
                    </div>
                </div>
            </div>)}
    </div>)
}
