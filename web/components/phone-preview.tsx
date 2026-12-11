'use client'

import { useState } from 'react'
import Image from 'next/image'

const countries = [
  { code: 'AR', name: 'Argentina' },
  { code: 'CL', name: 'Chile' },
  { code: 'CO', name: 'Colombia' },
  { code: 'ES', name: 'España' },
  { code: 'MX', name: 'México' },
  { code: 'PE', name: 'Perú' },
  { code: 'UY', name: 'Uruguay' },
]

const fieldClass =
  'w-full rounded-[10px] border border-border bg-background px-3 py-2.5 text-sm text-foreground focus-visible:outline-2 focus-visible:outline-offset-1 focus-visible:outline-primary'

export function PhonePreview() {
  const [country, setCountry] = useState('MX')

  return (
    <div
      role="group"
      aria-label="Vista previa interactiva del panel Evolución Xhirox AI"
      className="w-[300px] rounded-[40px] border border-border bg-device p-3 shadow-[0_40px_80px_-30px_rgba(47,107,255,0.45)]"
    >
      <div className="flex min-h-[560px] flex-col overflow-hidden rounded-[30px] bg-card">
        <div aria-hidden="true" className="flex justify-between px-5 pt-3 pb-1 text-[11px] text-muted-foreground">
          <span>9:41</span>
          <span>5G · 82%</span>
        </div>
        <div className="flex items-center gap-2.5 border-b border-border px-4.5 py-3.5">
          <Image src="/img/icon.webp" alt="" width={28} height={28} className="rounded-full" />
          <strong className="font-display text-[15px]">Evolución Xhirox AI</strong>
        </div>
        <p className="px-4.5 pt-3.5 pb-1 text-[11px] text-muted-foreground">
          {'Ajustes › Configuración avanzada'}
        </p>

        <div className="flex flex-col gap-1.5 border-b border-border px-4.5 py-3">
          <label htmlFor="pais" className="text-xs text-muted-foreground">
            País
          </label>
          <select id="pais" value={country} onChange={(e) => setCountry(e.target.value)} className={fieldClass}>
            {countries.map((c) => (
              <option key={c.code} value={c.code}>
                {c.name}
              </option>
            ))}
          </select>
          <span className="text-[11px] text-muted-foreground" aria-live="polite">
            Código guardado: <b className="font-medium text-accent">{country}</b>
          </span>
        </div>

        <div className="flex flex-col gap-1.5 border-b border-border px-4.5 py-3">
          <label htmlFor="ver" className="text-xs text-muted-foreground">
            Versión de Muun mostrada
          </label>
          <input id="ver" type="text" defaultValue="7.06 Xhirox" maxLength={24} autoComplete="off" className={fieldClass} />
          <span className="text-[11px] text-muted-foreground">
            Versión real: <b className="font-medium text-accent">7.06</b>
          </span>
        </div>

        <div className="flex flex-col gap-1.5 border-b border-border px-4.5 py-3">
          <label htmlFor="modelo" className="text-xs text-muted-foreground">
            Modelo de teléfono mostrado
          </label>
          <input id="modelo" type="text" defaultValue="Mi teléfono" maxLength={32} autoComplete="off" className={fieldClass} />
        </div>

        <div className="mx-4.5 mt-auto mb-4.5 flex items-center gap-2.5 rounded-xl border border-dashed border-border bg-background p-3 text-xs text-muted-foreground">
          <span aria-hidden="true" className="size-2 shrink-0 rounded-full bg-accent shadow-[0_0_0_4px_rgba(34,211,238,0.15)]" />
          Guardado solo en este dispositivo. No se envía a ningún servidor.
        </div>
      </div>
    </div>
  )
}
