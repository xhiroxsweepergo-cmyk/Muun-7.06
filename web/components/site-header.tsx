import Image from 'next/image'

export const REPO_URL = 'https://github.com/xhiroxsweepergo-cmyk/Muun-7.06/tree/evolucion-xhirox-ai'

const links = [
  { href: '#panel', label: 'Panel' },
  { href: '#cambios', label: 'Cambios' },
  { href: '#compilar', label: 'Compilar' },
]

export function SiteHeader() {
  return (
    <header className="sticky top-0 z-20 border-b border-border bg-background/80 backdrop-blur-md">
      <div className="mx-auto flex h-16 w-full max-w-6xl items-center justify-between px-5">
        <a href="#top" className="flex items-center gap-2.5 font-display font-semibold">
          <Image src="/img/icon.webp" alt="" width={32} height={32} className="rounded-full" />
          Evolución Xhirox AI
        </a>
        <nav aria-label="Principal" className="hidden md:block">
          <ul className="flex gap-7 text-sm text-muted-foreground">
            {links.map((link) => (
              <li key={link.href}>
                <a href={link.href} className="transition-colors hover:text-foreground focus-visible:text-foreground">
                  {link.label}
                </a>
              </li>
            ))}
          </ul>
        </nav>
        <a
          href={REPO_URL}
          target="_blank"
          rel="noopener noreferrer"
          className="inline-flex h-9 items-center rounded-full border border-border px-3.5 text-sm font-semibold transition-colors hover:border-muted-foreground focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-accent"
        >
          GitHub
        </a>
      </div>
    </header>
  )
}
