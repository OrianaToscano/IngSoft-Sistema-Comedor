import type React from "react"
import {useEffect, useRef, useState} from "react"

import {usePurchasableMenu} from "@/services/PurchasableServices"
import type {Purchasable} from "@/models/Purchasable"

interface PurchasableAutocompleteProps {
    value: number | null
    onValueChange: (value: number | null) => void
    label: string
    placeholder?: string
    showDetails?: boolean
}

export function PurchasableAutocomplete({
                                            value,
                                            onValueChange,
                                            label,
                                            placeholder = "Buscar producto...",
                                            showDetails = true,
                                        }: PurchasableAutocompleteProps) {
    const [isOpen, setIsOpen] = useState(false)
    const [searchQuery, setSearchQuery] = useState("")
    const [highlightedIndex, setHighlightedIndex] = useState(0)
    const inputRef = useRef<HTMLInputElement>(null)
    const dropdownRef = useRef<HTMLDivElement>(null)

    const {data: purchasables, isLoading} = usePurchasableMenu()

    const selectedPurchasable = purchasables?.find((p) => p.id === value)

    const filteredPurchasables = purchasables?.filter((purchasable) => purchasable.name.toLowerCase().includes(searchQuery.toLowerCase()) || purchasable.id.toString().includes(searchQuery),) || []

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
                setHighlightedIndex((prev) => (prev < filteredPurchasables.length - 1 ? prev + 1 : prev))
                break
            case "ArrowUp":
                e.preventDefault()
                setHighlightedIndex((prev) => (prev > 0 ? prev - 1 : 0))
                break
            case "Enter":
                e.preventDefault()
                if (filteredPurchasables[highlightedIndex]) {
                    handleSelect(filteredPurchasables[highlightedIndex])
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
                    onValueChange(null)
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
            onValueChange(null)
        }
        if (!newQuery) {
            onValueChange(null)
        }
    }

    const handleInputFocus = () => {
        setIsOpen(true)
    }

    const handleSelect = (purchasable: Purchasable) => {
        onValueChange(purchasable.id)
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

            value={selectedPurchasable && !isOpen ? selectedPurchasable.name : searchQuery}
            onChange={handleInputChange}
            onFocus={handleInputFocus}
            onKeyDown={handleKeyDown}
            placeholder={placeholder}
            autoComplete="off"
        />

        {isOpen && (<div
            className="absolute z-10 w-full mt-1 bg-gray-800 border border-gray-200 rounded-md shadow-lg max-h-60 overflow-auto">
            {isLoading ? (<div className="p-3 text-sm text-gray-300">Cargando combos y
                productos...</div>) : filteredPurchasables.length === 0 ? (
                <div className="p-3 text-sm text-gray-300">No se encontraron
                    combos ni productos</div>) : (filteredPurchasables.map((purchasable, index) => (<div
                key={purchasable.id}
                className={`p-3 cursor-pointer transition-colors ${index === highlightedIndex ? "bg-blue-700 text-white" : "hover:bg-gray-700 hover:text-white"}`}
                onClick={() => handleSelect(purchasable)}
                onMouseEnter={() => setHighlightedIndex(index)}
            >
                <div className="font-medium text-sm text-gray-300">{purchasable.name}</div>
                <div className="text-xs text-gray-300 mt-0.5">
                    ID: {purchasable.id} • ${purchasable.price.toFixed(2)} • {purchasable.category}
                </div>
            </div>)))}
        </div>)}

        {showDetails && selectedPurchasable && !isOpen && (
            <div className="mt-2 p-3 bg-card rounded-md border border-border">
                <div className="text-sm space-y-1">
                    <div className="flex justify-between">
                        <span className="font-medium text-muted-foreground">Precio:</span>
                        <span className="font-semibold text-foreground">${selectedPurchasable.price.toFixed(2)}</span>
                    </div>
                    <div className="flex justify-between">
                        <span className="font-medium text-muted-foreground">Categoría:</span>
                        <span className="text-foreground">{selectedPurchasable.category}</span>
                    </div>
                    {selectedPurchasable.description && (<div className="pt-1 border-t border-border mt-2">
                        <span className="font-medium text-muted-foreground">Descripción:</span>
                        <p className="text-muted-foreground mt-0.5">{selectedPurchasable.description}</p>
                    </div>)}
                </div>
            </div>)}
    </div>)
}
