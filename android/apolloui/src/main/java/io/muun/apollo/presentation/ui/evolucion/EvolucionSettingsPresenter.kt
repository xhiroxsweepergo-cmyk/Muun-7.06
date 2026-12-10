package io.muun.apollo.presentation.ui.evolucion

import io.muun.apollo.data.preferences.EvolucionSettingsRepository
import io.muun.apollo.presentation.ui.base.ParentPresenter
import io.muun.apollo.presentation.ui.base.SingleFragmentPresenter
import io.muun.apollo.presentation.ui.base.di.PerFragment
import javax.inject.Inject

@PerFragment
class EvolucionSettingsPresenter @Inject constructor(
    private val evolucionSettings: EvolucionSettingsRepository,
) : SingleFragmentPresenter<EvolucionSettingsView, ParentPresenter>() {

    fun countryCode(): String = evolucionSettings.countryCode

    fun setCountryCode(countryCode: String) {
        evolucionSettings.countryCode = countryCode
    }

    fun versionLabel(): String = evolucionSettings.versionLabel

    fun setVersionLabel(versionLabel: String) {
        evolucionSettings.versionLabel = versionLabel
    }

    fun deviceModel(): String = evolucionSettings.deviceModel

    fun setDeviceModel(deviceModel: String) {
        evolucionSettings.deviceModel = deviceModel
    }
}
