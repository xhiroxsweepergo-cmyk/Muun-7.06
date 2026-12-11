import { SectionHeading } from '@/components/section-heading'
import { CopyButton } from '@/components/copy-button'

const commands = [
  'libwallet/librs/makelibs.sh',
  'tools/bootstrap-gomobile.sh',
  'tools/libwallet-android.sh',
  './gradlew :android:apolloui:assembleProdRelease',
]

const requirements = ['OpenJDK 11+', 'Go 1.24.x', 'Android NDK ≥ 22', 'Docker ≥ 28', 'ANDROID_NDK_HOME']

export function BuildSection() {
  return (
    <section id="compilar" className="scroll-mt-16 border-t border-border py-22">
      <div className="mx-auto grid w-full max-w-6xl grid-cols-1 gap-10 px-5 md:grid-cols-2 md:gap-16">
        <div className="flex flex-col gap-5">
          <SectionHeading tag="Compilar" title="Cuatro comandos hasta tu APK.">
            Los requisitos completos están en BUILD.md. El APK queda en{' '}
            <code className="font-mono text-sm break-all text-foreground">
              android/apolloui/build/outputs/apk/prod/release/
            </code>
            .
          </SectionHeading>
          <ul aria-label="Requisitos" className="flex flex-wrap gap-2">
            {requirements.map((r) => (
              <li key={r} className="rounded-full border border-border px-3 py-1.5 text-[13px] text-muted-foreground">
                {r}
              </li>
            ))}
          </ul>
        </div>

        <div className="overflow-hidden rounded-lg border border-border bg-device">
          <div className="flex items-center justify-between border-b border-border px-3.5 py-2.5 text-xs text-muted-foreground">
            <span>terminal</span>
            <CopyButton text={commands.join('\n')} />
          </div>
          <pre className="overflow-x-auto p-4.5 font-mono text-[13px] leading-[1.8]">
            <span className="text-muted-foreground">{'# desde la raíz del repo'}</span>
            {commands.map((cmd) => (
              <span key={cmd} className="block">
                <span className="text-accent select-none">{'$ '}</span>
                {cmd}
              </span>
            ))}
          </pre>
        </div>
      </div>
    </section>
  )
}
