import { SectionHeading } from '@/components/section-heading'

const changes = [
  { done: true, title: 'Nombre de la app', body: 'La variante prod se muestra como Evolución Xhirox AI.' },
  { done: true, title: 'Ícono y logotipo', body: 'Nuevos ic_launcher y wordmark; fondo #0B0E14.' },
  {
    done: true,
    title: 'Pantalla de inicio',
    body: 'Muestra siempre el wordmark propio, sin el logo animado original.',
  },
  {
    done: false,
    title: 'applicationId sin cambios',
    body: 'Sigue como io.muun.apollo para no romper Google Services.',
  },
  {
    done: false,
    title: 'Sin datos falsificados',
    body: 'El modelo y la versión reales nunca se alteran frente a los servidores.',
  },
]

export function ChangesList() {
  return (
    <section id="cambios" className="scroll-mt-16 border-t border-border py-22">
      <div className="mx-auto grid w-full max-w-6xl grid-cols-1 gap-10 px-5 md:grid-cols-2 md:gap-16">
        <SectionHeading tag="Qué cambia" title="Identidad propia, base probada.">
          Una X en degradado azul a cian sobre azul noche, en cada densidad de pantalla. El resto del código de Muun
          se mantiene donde importa.
        </SectionHeading>
        <ul className="flex flex-col border-t border-border">
          {changes.map((c) => (
            <li key={c.title} className="flex gap-4 border-b border-border py-4.5">
              <span
                aria-hidden="true"
                className={`mt-0.5 grid size-5.5 shrink-0 place-items-center rounded-full border border-border text-xs ${
                  c.done ? 'text-accent' : 'text-muted-foreground'
                }`}
              >
                {c.done ? '✓' : '—'}
              </span>
              <div>
                <strong className="mb-0.5 block">{c.title}</strong>
                <span className="text-[15px] text-muted-foreground">{c.body}</span>
              </div>
            </li>
          ))}
        </ul>
      </div>
    </section>
  )
}
