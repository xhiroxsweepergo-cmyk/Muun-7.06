'use client'

import { useState } from 'react'

export function CopyButton({ text }: { text: string }) {
  const [label, setLabel] = useState('Copiar')

  async function handleCopy() {
    try {
      await navigator.clipboard.writeText(text)
      setLabel('Copiado')
    } catch {
      setLabel('No se pudo copiar')
    }
    setTimeout(() => setLabel('Copiar'), 1600)
  }

  return (
    <button
      type="button"
      onClick={handleCopy}
      aria-live="polite"
      className="rounded-lg border border-border bg-card px-2.5 py-1 text-xs text-foreground focus-visible:outline-2 focus-visible:outline-accent"
    >
      {label}
    </button>
  )
}
