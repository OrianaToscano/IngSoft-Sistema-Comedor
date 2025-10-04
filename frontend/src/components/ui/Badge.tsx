import type React from "react"

interface BadgeProps {
    children: React.ReactNode
    variant?: "default" | "success" | "warning" | "destructive"
    className?: string
}

export function Badge({children, variant = "default", className = ""}: BadgeProps) {
    const variants: Record<BadgeProps["variant"] & string, string> = {
        default: "bg-slate-800 text-slate-300",
        success: "bg-emerald-500/10 text-emerald-500 border border-emerald-500/20",
        warning: "bg-yellow-500/10 text-yellow-500 border border-yellow-500/20",
        destructive: "bg-red-500/10 text-red-500 border border-red-500/20",
    }

    return (
        <span
            className={`inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium ${variants[variant]} ${className}`}
        >
      {children}
    </span>
    )
}