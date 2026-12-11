import type { Metadata, Viewport } from 'next'
import { Geist, Geist_Mono, Space_Grotesk } from 'next/font/google'
import './globals.css'

const geist = Geist({ subsets: ['latin'], variable: '--font-geist' })
const geistMono = Geist_Mono({ subsets: ['latin'], variable: '--font-geist-mono' })
const spaceGrotesk = Space_Grotesk({
  subsets: ['latin'],
  weight: ['500', '600', '700'],
  variable: '--font-space-grotesk',
})

export const metadata: Metadata = {
  title: 'Evolución Xhirox AI — Muun, a tu manera',
  description:
    'Evolución Xhirox AI es un fork de código abierto de Muun Wallet para Android con identidad propia y un panel de personalización local.',
  icons: { icon: '/img/icon.webp' },
}

export const viewport: Viewport = {
  themeColor: '#0B0E14',
  colorScheme: 'dark',
}

export default function RootLayout({ children }: Readonly<{ children: React.ReactNode }>) {
  return (
    <html
      lang="es"
      className={`bg-background ${geist.variable} ${geistMono.variable} ${spaceGrotesk.variable}`}
    >
      <body className="font-sans text-foreground leading-relaxed antialiased">{children}</body>
    </html>
  )
}
