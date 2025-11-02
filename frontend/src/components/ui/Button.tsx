import React from "react"

interface ButtonProps extends React.ButtonHTMLAttributes<HTMLButtonElement> {
    variant?: "default" | "outline" | "ghost" | "disabled"
    size?: "sm" | "md" | "lg"
    children: React.ReactNode
}

export const Button = React.forwardRef<HTMLButtonElement, ButtonProps>(
    ({variant = "default", size = "md", className = "", children, ...props}, ref) => {
        const variants = {
            default: "rounded-md transition-colors bg-primary text-primary-foreground hover:bg-primary/90",
            outline: "border border-teal-500 text-teal-500 hover:bg-teal-500/10",
            ghost: "text-slate-300 hover:bg-slate-800",
            disabled: "rounded-md bg-muted text-muted-foreground cursor-not-allowed"
        }

        const sizes = {
            sm: "px-3 py-1.5 text-sm",
            md: "px-4 py-2 text-sm",
            lg: "px-6 py-3 text-lg",
        }

        return (
            <button
                ref={ref}
                className={`inline-flex items-center justify-center rounded-lg font-medium transition-colors disabled:cursor-not-allowed disabled:opacity-50 ${variants[variant]} ${sizes[size]} ${className}`}
                {...props}
            >
                {children}
            </button>
        )
    },
)

Button.displayName = "Button"
