import React from "react";

interface SectionProps extends React.HTMLAttributes<HTMLDivElement> {
    children: React.ReactNode
}

export const InfoSection = React.forwardRef<HTMLDivElement, SectionProps>(
    ({className = "", children, ...props}, ref) => {
        return (

            <section className="container mx-auto px-4 py-8">
                <div
                    ref={ref}
                    className={`bg-gradient-to-r from-primary/20 to-accent/20 rounded-xl p-8 border border-primary/30 ${className}`} {...props}>
                    <p className="text-foreground/80 leading-relaxed max-w-2xl">
                        {children}
                    </p>
                </div>
            </section>
        )
    })

InfoSection.displayName = "InfoSection"

export const InfoBody = React.forwardRef<HTMLDivElement, SectionProps>(
    ({className = "", children, ...props}, ref) => {
        return (
            <p ref={ref} className={`text-foreground/80 leading-relaxed max-w-2xl ${className}`} {...props}>
                {children}
            </p>
        )
    })

InfoBody.displayName = "InfoBody"

export const InfoTitle = React.forwardRef<HTMLDivElement, SectionProps>(
    ({className = "", children, ...props}, ref) => {
        return (
            <h2 ref={ref} className={`text-2xl font-semibold mb-2 text-pretty ${className}`} {...props}>{children}</h2>
        )
    })

InfoTitle.displayName = "InfoTitle"
