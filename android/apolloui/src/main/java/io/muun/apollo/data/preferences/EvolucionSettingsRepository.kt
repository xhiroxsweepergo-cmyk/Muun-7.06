package io.muun.apollo.data.preferences

import android.content.Context
import io.muun.apollo.data.preferences.rx.Preference
import javax.inject.Inject

/**
 * Stores the local customizations of this build (Evolución Xhirox AI).
 *
 * Everything here lives only on this device: nothing is sent to any server.
 */
class EvolucionSettingsRepository @Inject constructor(
    context: Context,
    repositoryRegistry: RepositoryRegistry,
) : BaseRepository(context, repositoryRegistry) {

    companion object {
        private const val COUNTRY_CODE = "country_code"
        private const val VERSION_LABEL = "version_label"
        private const val DEVICE_MODEL = "device_model"
    }

    override val fileName get() = "evolucion_xhirox_settings"

    private val countryCodePref: Preference<String>
        get() = rxSharedPreferences.getString(COUNTRY_CODE, "")

    private val versionLabelPref: Preference<String>
        get() = rxSharedPreferences.getString(VERSION_LABEL, "")

    private val deviceModelPref: Preference<String>
        get() = rxSharedPreferences.getString(DEVICE_MODEL, "")

    /** ISO-3166 alpha-2 country code, or an empty string when not configured. */
    var countryCode: String
        get() = countryCodePref.get() ?: ""
        set(value) = countryCodePref.set(value)

    /** Version label shown by this build, or an empty string to use the real one. */
    var versionLabel: String
        get() = versionLabelPref.get() ?: ""
        set(value) = versionLabelPref.set(value)

    /** Phone model label shown by this build, or an empty string when not configured. */
    var deviceModel: String
        get() = deviceModelPref.get() ?: ""
        set(value) = deviceModelPref.set(value)
}
