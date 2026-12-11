export function SectionHeading({
  tag,
  title,
  children,
  className = '',
}: {
  tag: string
  title: string
  children: React.ReactNode
  className?: string
}) {
  return (
    <div className={`flex max-w-2xl flex-col gap-3.5 ${className}`}>
      <span className="text-[13px] font-semibold text-accent">{tag}</span>
      <h2 className="font-display text-[clamp(32px,5vw,52px)] font-semibold text-balance">{title}</h2>
      <p className="text-[17px] text-pretty text-muted-foreground">{children}</p>
    </div>
  )
}
