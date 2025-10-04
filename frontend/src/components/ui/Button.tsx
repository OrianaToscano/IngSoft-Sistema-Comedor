import React from "react"

interface ButtonProps extends React.ButtonHTMLAttributes<HTMLButtonElement> {
    variant?: "default" | "outline" | "ghost"
    size?: "sm" | "md" | "lg"
    children: React.ReactNode
}

export const Button = React.forwardRef<HTMLButtonElement, ButtonProps>(
    ({variant = "default", size = "md", className = "", children, ...props}, ref) => {
        const variants = {
            default: "bg-teal-500 text-white hover:bg-teal-600 disabled:bg-slate-700 disabled:text-slate-500",
            outline: "border border-teal-500 text-teal-500 hover:bg-teal-500/10",
            ghost: "text-slate-300 hover:bg-slate-800",
        }

        const sizes = {
            sm: "px-3 py-1.5 text-sm",
            md: "px-4 py-2 text-base",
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
