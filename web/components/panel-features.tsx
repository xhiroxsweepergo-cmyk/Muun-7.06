import { SectionHeading } from '@/components/section-heading'

const iconProps = {
  viewBox: '0 0 24 24',
  fill: 'none',
  stroke: 'currentColor',
  strokeWidth: 1.6,
  'aria-hidden': true,
  className: 'size-6 text-accent',
} as const

const features = [
  {
    title: 'País',
    body: 'Elige tu país y se guarda su código ISO para mostrarlo en el panel.',
    file: 'EvolucionSettingsRepository.kt',
    icon: (
      <svg {...iconProps}>
        <circle cx="12" cy="12" r="9" />
        <path d="M3 12h18M12 3a14 14 0 0 1 0 18M12 3a14 14 0 0 0 0 18" />
      </svg>
    ),
  },
  {
    title: 'Versión mostrada',
    body: 'Una etiqueta de versión a tu gusto. La versión real siempre queda visible al lado.',
    file: 'EvolucionSettingsFragment.kt',
    icon: (
      <svg {...iconProps}>
        <path d="M4 7h16M4 12h10M4 17h6" />
      </svg>
    ),
  },
  {
    title: 'Modelo mostrado',
    body: 'Ponle nombre a tu teléfono dentro de la app. Solo cambia lo que ves tú.',
    file: 'ui/evolucion/',
    icon: (
      <svg {...iconProps}>
        <rect x="7" y="2.5" width="10" height="19" rx="2.5" />
        <path d="M11 18h2" />
      </svg>
    ),
  },
]

export function PanelFeatures() {
  return (
    <section id="panel" className="scroll-mt-16 border-t border-border py-22">
      <div className="mx-auto flex w-full max-w-6xl flex-col gap-12 px-5">
        <SectionHeading tag="El panel" title="Tres ajustes. Cero telemetría nueva.">
          Todo lo que personalizas se guarda en preferencias locales. La versión y el modelo reales siguen intactos
          para soporte y diagnóstico.
        </SectionHeading>
        <div className="grid grid-cols-1 gap-px overflow-hidden rounded-lg border border-border bg-border md:grid-cols-2 lg:grid-cols-3">
          {features.map((f) => (
            <article key={f.title} className="flex flex-col gap-2.5 bg-background p-7">
              {f.icon}
              <h3 className="font-display text-xl font-semibold">{f.title}</h3>
              <p className="text-[15px] text-muted-foreground">{f.body}</p>
              <code className="w-fit rounded-md border border-border bg-card px-1.5 py-0.5 font-mono text-xs">
                {f.file}
              </code>
            </article>
          ))}
        </div>
      </div>
    </section>
  )
}
