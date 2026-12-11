export function Notice() {
  return (
    <section className="border-t border-border py-22">
      <div className="mx-auto w-full max-w-6xl px-5">
        <div className="flex flex-col gap-3 rounded-lg border border-border bg-card p-7">
          <h3 className="font-display text-[22px] font-semibold">Antes de usarla con fondos reales</h3>
          <p className="text-pretty text-muted-foreground">
            Muun no es solo la app: también es su backend. Un APK recompilado apunta a los servidores de producción de
            Muun, así que puede no funcionar como billetera real. Para operar de verdad necesitas tu propio backend,
            tus claves y tu proyecto de Firebase. La licencia MIT exige conservar el aviso de copyright original.
          </p>
        </div>
      </div>
    </section>
  )
}
