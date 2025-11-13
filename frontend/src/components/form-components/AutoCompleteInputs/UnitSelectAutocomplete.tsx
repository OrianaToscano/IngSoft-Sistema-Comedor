import type React from "react"
import {useEffect, useRef, useState} from "react"

const UNIT_OPTIONS = [{id: 1, name: "kg"}, {id: 2, name: "unidades"}, {id: 3, name: "L"},]

interface UnitOption {
    id: number
    name: string
}

interface UnitSelectAutocompleteProps {
    value: string
    onValueChange: (value: string) => void
    label: string
    placeholder?: string
}

export function UnitSelectAutocomplete({
                                           value, onValueChange, label, placeholder,
                                       }: UnitSelectAutocompleteProps) {
    const [isOpen, setIsOpen] = useState(false)
    const [searchQuery, setSearchQuery] = useState("")
    const [highlightedIndex, setHighlightedIndex] = useState(0)
    const inputRef = useRef<HTMLInputElement>(null)
    const dropdownRef = useRef<HTMLDivElement>(null)

    const allUnits = UNIT_OPTIONS

    const selectedUnit = allUnits.find((u) => u.name === value)

    const filteredUnits = allUnits.filter((unit) => unit.name.toLowerCase().includes(searchQuery.toLowerCase()))

    useEffect(() => {
        setHighlightedIndex(0)
    }, [searchQuery])

    useEffect(() => {
        if (value === "") {
            setSearchQuery("")
        }
    }, [value])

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
                setHighlightedIndex((prev) => (prev < filteredUnits.length - 1 ? prev + 1 : prev))
                break
            case "ArrowUp":
                e.preventDefault()
                setHighlightedIndex((prev) => (prev > 0 ? prev - 1 : 0))
                break
            case "Enter":
                e.preventDefault()
                if (filteredUnits[highlightedIndex]) {
                    handleSelect(filteredUnits[highlightedIndex])
                }
                break
            case "Escape":
                e.preventDefault()
                setIsOpen(false)
                inputRef.current?.blur()
                break
            case "Backspace":
                if (value !== "") {
                    e.preventDefault()
                    onValueChange("")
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

        if (value !== "") {
            onValueChange("")
        }
    }

    const handleInputFocus = () => {
        setIsOpen(true)
        if (selectedUnit) {
            setSearchQuery('')
        }
    }

    const handleSelect = (unit: UnitOption) => {
        onValueChange(unit.name)
        setIsOpen(false)
        setSearchQuery("")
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
            value={selectedUnit && !isOpen ? selectedUnit.name : searchQuery}
            onChange={handleInputChange}
            onFocus={handleInputFocus}
            onKeyDown={handleKeyDown}
            placeholder={placeholder}
            readOnly={!isOpen && !!selectedUnit}
            autoComplete="off"
        />

        {isOpen && (<div
            className="absolute z-10 w-full mt-1 bg-gray-800 border border-gray-200 rounded-md shadow-lg max-h-60 overflow-auto">
            {filteredUnits.length === 0 ? (<div className="p-3 text-sm text-gray-300">No se encontraron
                unidades</div>) : (filteredUnits.map((unit, index) => (<div
                key={unit.id}
                className={`p-3 cursor-pointer transition-colors ${index === highlightedIndex ? "bg-blue-700 text-white" : "hover:bg-gray-700 hover:text-white"}`}
                onClick={() => handleSelect(unit)}
                onMouseEnter={() => setHighlightedIndex(index)}
            >
                <div className="font-medium text-sm text-gray-300">{unit.name}</div>
            </div>)))}
        </div>)}
    </div>)
}