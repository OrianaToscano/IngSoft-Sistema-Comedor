import React from "react"

interface CardProps extends React.HTMLAttributes<HTMLDivElement> {
    children: React.ReactNode
}

export const Card = React.forwardRef<HTMLDivElement, CardProps>(({className = "", children, ...props}, ref) => {
    return (
        <div ref={ref} className={`bg-slate-800/50 border border-slate-700 rounded-lg ${className}`} {...props}>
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
            <div ref={ref} className={`p-6 ${className}`} {...props}>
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
            <div ref={ref} className={`px-6 pb-4 ${className}`} {...props}>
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
