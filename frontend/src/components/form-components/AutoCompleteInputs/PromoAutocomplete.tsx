import type React from "react"
import {useEffect, useMemo, useRef, useState} from "react"

import {useGetPromosAdmin} from "@/services/PromoServices.ts";

import {PromoShow} from "@/models/Promo.ts";


const getStatus = (active: boolean) => {
    return active ? "Activa" : "Inactiva"
}

interface PromoAutocompleteProps {
    value: number | null
    onValueChange: (id: number | null, active: boolean | null, name: string | null) => void
    label: string
    placeholder?: string
    showDetails?: boolean
}


export function PromoAutocomplete({value, onValueChange, label, placeholder, showDetails = true}: PromoAutocompleteProps) {
    const [isOpen, setIsOpen] = useState(false)
    const [searchQuery, setSearchQuery] = useState("")
    const [highlightedIndex, setHighlightedIndex] = useState(0)
    const inputRef = useRef<HTMLInputElement>(null)
    const dropdownRef = useRef<HTMLDivElement>(null)

    const {data: promos, isLoading} = useGetPromosAdmin()

    const selectedPromos = useMemo(() => {
        return promos?.find((promo) => promo.id === value)
    }, [promos, value])

    const filteredPromos = useMemo(() => {
        const query = searchQuery.toLowerCase()
        return promos?.filter((promo) => (
            promo.name.toLowerCase().includes(query) ||
            promo.description.toLowerCase().includes(query)) ||
            (promo.active && "activa".includes(query.toString())) ||
            (!promo.active && "inactiva".includes(query.toLowerCase()))) || []
    }, [promos, searchQuery])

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
                setHighlightedIndex((prev) => (prev < filteredPromos.length - 1 ? prev + 1 : prev))
                break
            case "ArrowUp":
                e.preventDefault()
                setHighlightedIndex((prev) => (prev > 0 ? prev - 1 : 0))
                break
            case "Enter":
                e.preventDefault()
                if (filteredPromos[highlightedIndex]) {
                    handleSelect(filteredPromos[highlightedIndex])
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
                    onValueChange(null, null, null)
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
            onValueChange(null, null, null)
        }
        if (!newQuery) {
            onValueChange(null, null, null)
        }
    }

    const handleInputFocus = () => {
        setIsOpen(true)
    }

    const handleSelect = (promo: PromoShow) => {
        onValueChange(promo.id, promo.active, promo.name)
        setIsOpen(false)
        inputRef.current?.blur()
    }

    return (
        <div className="relative" ref={dropdownRef}>
        <label className="block text-sm font-medium mb-1" htmlFor={label}>
            {label}
        </label>
        <input
            ref={inputRef}
            id={label}
            type="text"
            className="border rounded-md p-2 w-full bg-background border-input focus:border-ring focus:ring-1 focus:ring-ring outline-none transition-colors text-foreground"
            value={selectedPromos && !isOpen ? selectedPromos.name : searchQuery}
            onChange={handleInputChange}
            onFocus={handleInputFocus}
            onKeyDown={handleKeyDown}
            placeholder={placeholder}
            autoComplete="off"
        />

        {isOpen && (<div
            className="absolute z-10 w-full mt-1 bg-gray-800 border rounded-md shadow-lg max-h-60 overflow-auto border-input outline-none">
            {isLoading ? (
            <div className="p-3 text-sm text-gray-300">Cargando promociones...</div>) : filteredPromos.length === 0 ? (
            <div className="p-3 text-sm text-gray-300">No se encontraron promociones</div>) : (filteredPromos.map((promo, index) => (
                <div key={promo.id}
                     className={`p-3 cursor-pointer transition-colors ${index === highlightedIndex ? "bg-emerald-800 text-white" : "hover:bg-gray-700 hover:text-white"}`}
                     onClick={() => handleSelect(promo)}
                     onMouseEnter={() => setHighlightedIndex(index)}>
                    <div className="font-medium text-sm text-gray-300">{promo.name}</div>
                    <div className="text-xs text-gray-300 mt-0.5">
                        Nombre de la promocion: {promo.name} •
                        Descripción: {promo.description} •
                        Estado actual: {getStatus(promo.active)}
                    </div>
                </div>)))}
            </div>)}

        {showDetails && selectedPromos && !isOpen && (<div className="mt-2 p-3 bg-card rounded-md border border-border">
            <div
                className="text-sm space-y-1">
                <div className="flex justify-between">
                    <span className="font-medium text-muted-foreground">Nombre de la promoción:</span>
                    <span className="font-semibold text-foreground">{selectedPromos.name}</span>
                </div>
                <div className="flex justify-between">
                    <span className="font-medium text-muted-foreground">Descripción de la promoción:</span>
                    <span className="font-semibold text-foreground">{selectedPromos.description}</span>
                </div>
                <div className="flex justify-between">
                    <span className="font-medium text-muted-foreground">Estado actual:</span>
                    <span className="text-foreground">{getStatus(selectedPromos.active)}</span>
                </div>
            </div>
        </div>)}
    </div>)
}
