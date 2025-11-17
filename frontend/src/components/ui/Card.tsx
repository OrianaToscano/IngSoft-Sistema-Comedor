import React from "react"
import { ChevronDown } from "lucide-react"

interface CardProps extends React.HTMLAttributes<HTMLDivElement> {
    children: React.ReactNode
    variant?: 'default' | 'promo'
}

export const Card = React.forwardRef<HTMLDivElement, CardProps>(({variant = 'default', className = "", children, ...props}, ref) => {
    const baseClasses = variant === 'promo'
        ? 'bg-emerald-900 border-emerald-700'
        : 'bg-slate-800/50 border-slate-700 rounded-lg'

    return (
        <div ref={ref} className={`${baseClasses} ${className}`} {...props}>
            {children}
        </div>
    )
})

Card.displayName = "Card"

interface CardHeaderProps extends React.HTMLAttributes<HTMLDivElement> {
    children: React.ReactNode
}

export const CardHeader = React.forwardRef<HTMLDivElement, CardHeaderProps>(
    ({className = "", children, ...props}, ref) => {
        return (
            <div ref={ref} className={`${className} p-6 `} {...props}>
                {children}
            </div>
        )
    },
)

CardHeader.displayName = "CardHeader"

interface CardTitleProps extends React.HTMLAttributes<HTMLHeadingElement> {
    children: React.ReactNode
}

export const CardTitle = React.forwardRef<HTMLHeadingElement, CardTitleProps>(
    ({className = "", children, ...props}, ref) => {
        return (
            <h3 ref={ref} className={`text-xl font-semibold text-white ${className}`} {...props}>
                {children}
            </h3>
        )
    },
)

CardTitle.displayName = "CardTitle"

interface CardDescriptionProps extends React.HTMLAttributes<HTMLParagraphElement> {
    children: React.ReactNode
}

export const CardDescription = React.forwardRef<HTMLParagraphElement, CardDescriptionProps>(
    ({className = "", children, ...props}, ref) => {
        return (
            <p ref={ref} className={`text-sm text-muted-foreground ${className}`} {...props}>
                {children}
            </p>
        )
    },
)

CardDescription.displayName = "CardDescription"

interface CardContentProps extends React.HTMLAttributes<HTMLDivElement> {
    children: React.ReactNode
}

export const CardContent = React.forwardRef<HTMLDivElement, CardContentProps>(
    ({className = "", children, ...props}, ref) => {
        return (
            <div ref={ref} className={`${className} px-6 pb-4 `} {...props}>
                {children}
            </div>
        )
    },
)

CardContent.displayName = "CardContent"

interface CardFooterProps extends React.HTMLAttributes<HTMLDivElement> {
    children: React.ReactNode
}

export const CardFooter = React.forwardRef<HTMLDivElement, CardFooterProps>(
    ({className = "", children, ...props}, ref) => {
        return (
            <div ref={ref} className={`px-6 pb-6 pt-0 ${className}`} {...props}>
                {children}
            </div>
        )
    },
)

CardFooter.displayName = "CardFooter"

interface CollapsibleCardProps extends React.HTMLAttributes<HTMLDivElement> {
    children: React.ReactNode
    defaultOpen?: boolean
}

export const CollapsibleCard = React.forwardRef<HTMLDivElement, CollapsibleCardProps>(
    ({className = "", children, defaultOpen = false, ...props}, ref) => {
        const [isOpen, setIsOpen] = React.useState(defaultOpen);

        return (
            <div ref={ref} className={`bg-slate-800/50 border border-slate-700 rounded-lg ${className}`} {...props}>
                {React.Children.map(children, child =>
                    React.isValidElement(child)
                        ? React.cloneElement(child, { isOpen, onToggle: () => setIsOpen(!isOpen) } as never)
                        : child
                )}
            </div>
        )
    }
)

CollapsibleCard.displayName = "CollapsibleCard"

interface CollapsibleCardHeaderProps extends React.HTMLAttributes<HTMLDivElement> {
    children: React.ReactNode
    isOpen?: boolean
    onToggle?: () => void
}

export const CollapsibleCardHeader = React.forwardRef<HTMLDivElement, CollapsibleCardHeaderProps>(
    ({className = "", children, isOpen, onToggle, ...props}, ref) => {
        return (
            <div
                ref={ref}
                className={` ${className} flex justify-between items-center cursor-pointer hover:bg-slate-700/30 transition-colors`}
                onClick={onToggle}
                {...props}
            >
                {children}
                <ChevronDown
                    className={`h-5 w-5 text-slate-400 transition-transform duration-200 ${isOpen ? 'rotate-180' : ''}`}
                />
            </div>
        )
    },
)

CollapsibleCardHeader.displayName = "CollapsibleCardHeader"