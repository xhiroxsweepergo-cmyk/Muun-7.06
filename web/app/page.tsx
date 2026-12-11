import { SiteHeader } from '@/components/site-header'
import { Hero } from '@/components/hero'
import { PanelFeatures } from '@/components/panel-features'
import { ChangesList } from '@/components/changes-list'
import { BuildSection } from '@/components/build-section'
import { Notice } from '@/components/notice'
import { SiteFooter } from '@/components/site-footer'

export default function Page() {
  return (
    <>
      <SiteHeader />
      <main id="top">
        <Hero />
        <PanelFeatures />
        <ChangesList />
        <BuildSection />
        <Notice />
      </main>
      <SiteFooter />
    </>
  )
}
