import type React from "react"
import {useEffect, useMemo, useRef, useState} from "react"

import {useGetUsers} from "@/services/UserServices.ts"
import {ROLE_USER} from "@/config/constants/roles.ts"

import type {User} from "@/models/User.ts"


const getRoleDisplayName = (role: string) => {
    return role === ROLE_USER ? 'usuario' : 'empleado'
}

interface UserAutocompleteProps {
    value: string | null
    onValueChange: (username: string | null, role: string | null) => void
    label: string
    placeholder?: string
    showDetails?: boolean
}


export function UserAutocomplete({
                                     value, onValueChange, label, placeholder, showDetails = true
                                 }: UserAutocompleteProps) {
    const [isOpen, setIsOpen] = useState(false)
    const [searchQuery, setSearchQuery] = useState("")
    const [highlightedIndex, setHighlightedIndex] = useState(0)
    const inputRef = useRef<HTMLInputElement>(null)
    const dropdownRef = useRef<HTMLDivElement>(null)

    const {data: users, isLoading} = useGetUsers()

    const availableUsers = useMemo(() => {
        return users?.filter((user) => user.role !== "ADMIN") || []
    }, [users])

    const selectedUser = useMemo(() => {
        return availableUsers.find((user) => user.username === value)
    }, [availableUsers, value])

    const filteredUsers = useMemo(() => {
        const query = searchQuery.toLowerCase()
        return availableUsers.filter((user) => user.name.toLowerCase().includes(query) || user.username.toLowerCase().includes(query))
    }, [availableUsers, searchQuery])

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
                setHighlightedIndex((prev) => (prev < filteredUsers.length - 1 ? prev + 1 : prev))
                break
            case "ArrowUp":
                e.preventDefault()
                setHighlightedIndex((prev) => (prev > 0 ? prev - 1 : 0))
                break
            case "Enter":
                e.preventDefault()
                if (filteredUsers[highlightedIndex]) {
                    handleSelect(filteredUsers[highlightedIndex])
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

    const handleSelect = (user: User) => {
        onValueChange(user.username, user.role)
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
            value={selectedUser && !isOpen ? selectedUser.name : searchQuery}
            onChange={handleInputChange}
            onFocus={handleInputFocus}
            onKeyDown={handleKeyDown}
            placeholder={placeholder}
            autoComplete="off"
        />

        {isOpen && (<div
            className="absolute z-10 w-full mt-1 bg-gray-800 border border-gray-200 rounded-md shadow-lg max-h-60 overflow-auto">
            {isLoading ? (
                <div className="p-3 text-sm text-gray-300">Cargando usuarios...</div>) : filteredUsers.length === 0 ? (
                <div className="p-3 text-sm text-gray-300">No se encontraron
                    usuarios</div>) : (filteredUsers.map((user, index) => (<div
                key={user.username}
                className={`p-3 cursor-pointer transition-colors ${index === highlightedIndex ? "bg-blue-700 text-white" : "hover:bg-gray-700 hover:text-white"}`}
                onClick={() => handleSelect(user)}
                onMouseEnter={() => setHighlightedIndex(index)}
            >
                <div className="font-medium text-sm text-gray-300">{user.name}</div>
                <div className="text-xs text-gray-300 mt-0.5">
                    Nombre de usuario: {user.username} •
                    Nombre: {user.name} •
                    Apellido: {user.surname} •
                    Rol actual: {getRoleDisplayName(user.role)}
                </div>
            </div>)))}
        </div>)}

        {showDetails && selectedUser && !isOpen && (<div className="mt-2 p-3 bg-card rounded-md border border-border">
            <div
                className="text-sm space-y-1">
                <div className="flex justify-between">
                    <span className="font-medium text-muted-foreground">Nombre de usuario:</span>
                    <span className="text-foreground">{selectedUser.username}</span>
                </div>
                <div className="flex justify-between">
                    <span className="font-medium text-muted-foreground">Nombre:</span>
                    <span className="font-semibold text-foreground">{selectedUser.name}</span>
                </div>
                <div className="flex justify-between">
                    <span className="font-medium text-muted-foreground">Apellido:</span>
                    <span className="text-foreground">{selectedUser.surname}</span>
                </div>
                <div className="flex justify-between">
                    <span className="font-medium text-muted-foreground">Rol actual:</span>
                    <span className="text-foreground">{getRoleDisplayName(selectedUser.role)}</span>
                </div>
            </div>
        </div>)}
    </div>)
}
