import type React from "react"
import {useMemo, useState} from "react"

import {UserAutocomplete} from "./UserAutocomplete"
import {useToast} from "@/hooks/use-toast"
import {useUpdateRole} from "@/services/UserServices"
import {ROLE_EMPLOYEE, ROLE_USER} from "@/config/roles"


export default function UpdateRoleForm() {
    const [selectedUser, setSelectedUser] = useState<{ username: string, role: string } | null>(null)
    const {toast} = useToast()

    const update = useUpdateRole()

    const handleSubmit = (e: React.FormEvent) => {
        e.preventDefault()

        if (!selectedUser) {
            toast({title: "Error", description: "Se debe seleccionar un usuario", variant: "destructive"})
            return
        }

        update.mutate({username: selectedUser.username}, {
            onSuccess: () => {
                toast({title: "Rol actualizado correctamente"})
                setSelectedUser(null)
            }, onError: (error: any) => {
                toast({
                    variant: "destructive", title: "Error al actualizar", description: String(error?.message ?? error)
                })
            }
        })
    }

    const {text, colorClass} = useMemo(() => {
        const role = selectedUser?.role?.toUpperCase()

        if (role === ROLE_USER) {
            return {text: "Promover a empleado", colorClass: "bg-blue-600 hover:bg-blue-700"}
        }

        if (role === ROLE_EMPLOYEE) {
            return {text: "Degradar a usuario", colorClass: "bg-red-600 hover:bg-red-700"}
        }

        return {text: "Actualizar rol", colorClass: "bg-gray-400 hover:bg-gray-500"}
    }, [selectedUser?.role])

    return (<form onSubmit={handleSubmit} className="space-y-4">
        <UserAutocomplete
            value={selectedUser?.username ?? null}
            onValueChange={(username, role) => {
                if (username && role) {
                    setSelectedUser({username, role})
                } else {
                    setSelectedUser(null)
                }
            }}
            label="Usuario a promover/degradar"
            placeholder="Seleccionar usuario..."
        />

        <button
            type="submit"
            className={`text-white px-4 py-2 rounded-md disabled:opacity-50 disabled:cursor-not-allowed ${colorClass}`}
            disabled={selectedUser === null || update.isPending}
        >
            {update.isPending ? "Actualizando..." : text}
        </button>
    </form>)
}
