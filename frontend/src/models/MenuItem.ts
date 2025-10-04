export interface MenuItem {
    id: string
    name: string
    description: string
    price: number
    category: string
    available: boolean
}

export interface CartItem extends MenuItem {
    quantity: number
}
