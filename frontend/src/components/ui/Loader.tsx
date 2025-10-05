import type React from "react"

interface LoaderProps {
    size?: "sm" | "md" | "lg"
    className?: string
}

const sizeClasses = {
    sm: "w-4 h-4",
    md: "w-8 h-8",
    lg: "w-12 h-12",
}

export const Loader: React.FC<LoaderProps> = ({size = "md", className = ""}) => {
    const sizeClass = sizeClasses[size]

    return (
        <div className={`${sizeClass} ${className}`}>
            <div className="w-full h-full border-4 border-primary/30 border-t-primary rounded-full animate-spin"/>
        </div>
    )

}

export default Loader
