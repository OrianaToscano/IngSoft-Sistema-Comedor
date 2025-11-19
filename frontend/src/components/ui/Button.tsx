import React from "react"

interface ButtonProps extends React.ButtonHTMLAttributes<HTMLButtonElement> {
    variant?: "default" | "outline" | "ghost" | "disabled" | "secondary" | "iconGhost" | "rule" | "reward"
    size?: "sm" | "md" | "lg"
    children: React.ReactNode
}

export const Button = React.forwardRef<HTMLButtonElement, ButtonProps>(
    ({ variant = "default", size = "md", className = "", children, ...props }, ref) => {
        const variants = {
            default: "bg-primary text-primary-foreground hover:bg-primary/90",
            outline: "border border-teal-500 text-teal-500 hover:bg-teal-500/10",
            ghost: "text-slate-300 hover:bg-slate-800",
            secondary: "bg-muted text-foreground hover:bg-muted/70",
            iconGhost: "text-muted-foreground hover:text-foreground hover:bg-muted/20 p-1 rounded-md",
            disabled: "bg-muted text-muted-foreground cursor-not-allowed",
            rule: "bg-blue-500/20 text-blue-300 border border-blue-500/30 hover:bg-blue-500/30",
            reward: "bg-green-500/20 text-green-300 border border-green-500/30 hover:bg-green-500/30",
        }

        const sizes = {
            sm: "px-3 py-1.5 text-sm",
            md: "px-4 py-2 text-sm",
            lg: "px-6 py-3 text-lg",
        }

        return (
            <button
                ref={ref}
                className={`inline-flex items-center justify-center rounded-md font-medium transition-colors disabled:cursor-not-allowed disabled:opacity-50 ${variants[variant]} ${sizes[size]} ${className}`}
                {...props}
            >
                {children}
            </button>
        )
    },
)

Button.displayName = "Button"