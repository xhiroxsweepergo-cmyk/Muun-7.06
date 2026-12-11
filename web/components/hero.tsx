import { PhonePreview } from '@/components/phone-preview'

const btnBase =
  'inline-flex h-11 items-center justify-center rounded-full px-5 text-[15px] font-semibold transition focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-accent'

export function Hero() {
  return (
    <section className="relative overflow-hidden pt-18 pb-24 lg:pt-24 lg:pb-30">
      <div
        aria-hidden="true"
        className="xmark pointer-events-none absolute -top-10 -right-44 z-0 size-[620px] lg:top-1/2 lg:right-10 lg:size-[720px] lg:-translate-y-1/2"
      >
        <span />
        <span />
      </div>

      <div className="relative z-10 mx-auto flex w-full max-w-6xl flex-col gap-14 px-5 lg:flex-row lg:items-center lg:justify-between">
        <div className="flex flex-col gap-6 lg:max-w-xl">
          <span className="reveal inline-flex w-fit items-center gap-2 rounded-full border border-border px-3 py-1.5 text-[13px] text-muted-foreground">
            <b className="font-semibold text-accent">Fork abierto</b> de Muun Wallet para Android
          </span>
          <h1
            className="reveal font-display text-[clamp(44px,9vw,92px)] font-bold text-balance"
            style={{ animationDelay: '0.1s' }}
          >
            La billetera,
            <br />
            <span className="grad-text">a tu manera.</span>
          </h1>
          <p
            className="reveal max-w-lg text-lg text-pretty text-muted-foreground"
            style={{ animationDelay: '0.2s' }}
          >
            Evolución Xhirox AI toma el código MIT de Muun, le da identidad propia y suma un panel de
            personalización que vive solo en tu teléfono.
          </p>
          <div className="reveal flex flex-wrap gap-3" style={{ animationDelay: '0.3s' }}>
            <a href="#compilar" className={`${btnBase} bg-foreground text-background hover:-translate-y-px`}>
              Compilar el APK
            </a>
            <a href="#panel" className={`${btnBase} border border-border hover:border-muted-foreground`}>
              Ver el panel
            </a>
          </div>
        </div>

        <div className="reveal flex justify-center" style={{ animationDelay: '0.45s' }}>
          <PhonePreview />
        </div>
      </div>
    </section>
  )
}
