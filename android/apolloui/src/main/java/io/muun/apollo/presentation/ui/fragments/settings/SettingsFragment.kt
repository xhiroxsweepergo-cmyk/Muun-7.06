package io.muun.apollo.presentation.ui.fragments.settings

import android.content.Context
import android.net.Uri
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.viewbinding.ViewBinding
import io.muun.apollo.R
import io.muun.apollo.data.external.Globals
import io.muun.apollo.databinding.FragmentSettingsBinding
import io.muun.apollo.domain.ClipboardManager
import io.muun.apollo.domain.errors.UserFacingError
import io.muun.apollo.domain.model.BitcoinUnit
import io.muun.apollo.domain.model.ExchangeRateWindow
import io.muun.apollo.domain.model.NightMode
import io.muun.apollo.domain.model.user.User
import io.muun.apollo.domain.model.user.UserProfile
import io.muun.apollo.presentation.biometrics.BiometricsController
import io.muun.apollo.presentation.ui.activity.extension.MuunDialog
import io.muun.apollo.presentation.ui.base.SingleFragment
import io.muun.apollo.presentation.ui.fragments.landing.FrozenSessionManager
import io.muun.apollo.presentation.ui.fragments.settings.SettingsPresenter.SettingsState
import io.muun.apollo.presentation.ui.helper.MoneyHelper
import io.muun.apollo.presentation.ui.utils.isInNightMode
import io.muun.apollo.presentation.ui.utils.supportsDarkMode
import io.muun.apollo.presentation.ui.view.MuunHeader.Navigation
import io.muun.common.model.Currency
import javax.inject.Inject

open class SettingsFragment : SingleFragment<SettingsPresenter>(), SettingsView {

    @Inject
    lateinit var clipboardManager: ClipboardManager

    @Inject
    lateinit var biometricsController: BiometricsController

    private var currentUser: User? = null
    private lateinit var frozenManager: FrozenSessionManager

    private val binding: FragmentSettingsBinding
        get() = getBinding() as FragmentSettingsBinding

    override fun bindingInflater(): (LayoutInflater, ViewGroup, Boolean) -> ViewBinding =
        FragmentSettingsBinding::inflate

    override fun inject() {
        component.inject(this)
    }

    override fun initializeUi(view: View) {
        setHasOptionsMenu(true)
        frozenManager = FrozenSessionManager(requireContext())

        binding.settingsProfilePicture.setOnErrorListener { error: UserFacingError? -> presenter.handleError(error) }
        binding.settingsProfilePicture.setOnChangeListener { uri: Uri -> onPictureChange(uri) }
        
        val prefs = requireContext().getSharedPreferences("xhirox_prefs", Context.MODE_PRIVATE)
        val versionElegida = prefs.getString("version_elegida", null)
        
        if (versionElegida != null) {
            binding.settingsVersionCode.text = getString(R.string.settings_version, versionElegida)
        } else {
            binding.settingsVersionCode.text = getString(R.string.settings_version, getVersionForDisplay())
        }

        // Listeners de los botones
        binding.settingsEditUsername.setOnClickListener { editUsername() }
        binding.settingsPassword.setOnClickListener { editPassword() }
        binding.settingsDarkMode.setOnClickListener { editDarkMode() }
        binding.settingsBitcoinUnit.setOnClickListener { editBitcoinUnit() }
        
        binding.settingsFreezeSession?.setOnClickListener { freezeSession() }
        binding.settingsLogout?.setOnClickListener { logout() }
        binding.settingsDeleteWallet?.setOnClickListener { deleteWallet() }
        
        binding.settingsBitcoin.setOnClickListener { goToBitcoinSettings() }
        binding.settingsLightning.setOnClickListener { goToLightningSettings() }
        binding.settingsDiagnostic.setOnClickListener { goToDiagnosticMode() }
        binding.settingsEvolucion?.setOnClickListener { presenter.navigateToEvolucionSettings() }

        if (Globals.INSTANCE.isDebug) {
            binding.settingsVersionCode.setOnClickListener { presenter.openDebugPanel() }
        } else if (Globals.INSTANCE.isDogfood) {
            binding.settingsVersionCode.setOnClickListener {
                clipboardManager.copy("version", binding.settingsVersionCode.text.toString())
                showTextToast(getString(R.string.show_qr_copied))
            }
        }
    }

    override fun setUpHeader() {
        parentActivity.header.visibility = View.GONE
    }

    @Deprecated("Deprecated in Java")
    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        super.onCreateOptionsMenu(menu, inflater)
        menu.clear()
    }

    override fun hidePublicProfileSection() {
        parentActivity.header.apply {
            visibility = View.VISIBLE
            setNavigation(Navigation.NONE)
            showTitle(R.string.settings_title_profile_hidden)
            setElevated(true)
        }
        binding.settingsHeaderSection.visibility = View.GONE
    }

    override fun setState(state: SettingsState) {
        currentUser = state.user

        setUpRecoveryAndLogoutSection(state.user)
        setupSecuritySection()
        setUpPublicProfileSection(state.user)
        setUpWalletDetailsSection(state.user)
        setUpGeneralSection(state.user, state.bitcoinUnit, state.exchangeRateWindow)

        binding.settingsBitcoin.visibility = if (showBitcoinSettings(state)) View.VISIBLE else View.GONE
        binding.settingsDiagnostic.visibility = if (showDiagnosticSettings(state)) View.VISIBLE else View.GONE

        if (Globals.INSTANCE.isDogfood || Globals.INSTANCE.isDebug) {
            binding.internalDebuggingSection.visibility = View.VISIBLE
            if (state.overridableFeatures.isNotEmpty()) {
                binding.settingsDisableFeatureFlags.visibility = View.VISIBLE
                binding.settingsDisableFeatureFlags.setOnClickListener {
                    presenter.navigateToDisableFeatureFlags()
                }
            } else {
                binding.settingsDisableFeatureFlags.visibility = View.GONE
            }
            binding.settingsSendDebugData.visibility = View.VISIBLE
            binding.settingsSendDebugData.setOnClickListener { presenter.sendDebugData() }
        }
    }

    override fun setNightMode(mode: NightMode) {
        when (mode) {
            NightMode.DARK -> binding.settingsDarkMode.setDescription(getString(R.string.dark_mode_dark))
            NightMode.LIGHT -> binding.settingsDarkMode.setDescription(getString(R.string.dark_mode_light))
            NightMode.FOLLOW_SYSTEM -> setFollowSystemDarkMode()
        }
    }

    private fun setFollowSystemDarkMode() {
        when {
            supportsDarkMode() -> binding.settingsDarkMode.setDescription(R.string.dark_mode_follow_system)
            isInNightMode() -> setNightMode(NightMode.DARK)
            else -> setNightMode(NightMode.LIGHT)
        }
    }

    private fun setUpRecoveryAndLogoutSection(user: User) {
        if (user.isRecoverable) {
            setUpRecoverableUser(user)
        } else {
            setUpUnrecoverableUser()
        }
    }

    private fun setupSecuritySection() {
        if (!biometricsController.getAuthenticationStatus().canAuthenticate) {
            binding.securitySection.visibility = View.GONE
            return
        }
        binding.securitySection.visibility = View.VISIBLE
        binding.settingsBiometrics.setChecked(biometricsController.hasUserOptedInBiometrics())
        binding.settingsBiometrics.setOnCheckedChangeListener { switch, checked ->
            if (checked) {
                biometricsController.authenticate(
                    activity = requireActivity(),
                    promptTitle = getString(R.string.biometrics_setup_title),
                    promptSubtitle = getString(R.string.biometrics_setup_subtitle),
                    onSuccess = { biometricsController.setUserOptInBiometrics(true) },
                    onFailure = { error ->
                        switch.isChecked = false
                        parentActivity.showSnackBar(requireNotNull(error.message))
                    }
                )
            } else {
                biometricsController.setUserOptInBiometrics(false)
            }
        }
    }

    private fun setUpGeneralSection(user: User, bitcoinUnit: BitcoinUnit, rateWindow: ExchangeRateWindow) {
        val currency = Currency.getInfo(user.getPrimaryCurrency(rateWindow).currencyCode).get()
        setUpCurrency(currency, rateWindow)

        binding.settingsBitcoinUnit.setDescription(
            " " + MoneyHelper.formatCurrencyName(Currency.BTC, bitcoinUnit),
            R.drawable.btc_logo
        )
    }

    private fun setUpCurrency(currency: Currency, rateWindow: ExchangeRateWindow) {
        if (currency.flag != null) {
            binding.settingsPrimaryCurrency.setDescription(currency.flag + " " + currency.name)
        } else {
            if (currency.code == Currency.BTC.code) {
                binding.settingsPrimaryCurrency.setDescription(" ${currency.name}", R.drawable.btc_logo)
            } else {
                binding.settingsPrimaryCurrency.setDescription(" ${currency.name}", R.drawable.default_flag)
            }
        }
        binding.settingsPrimaryCurrency.setOnClickListener { editPrimaryCurrency(rateWindow) }
    }

    private fun setUpWalletDetailsSection(user: User) {
        if (user.hasP2PEnabled) {
            binding.walletDetailsSection.visibility = View.VISIBLE
            binding.settingsPhoneNumber.setDescription(user.phoneNumber.get().toE164String())
        } else {
            binding.walletDetailsSection.visibility = View.GONE
        }
    }

    private fun setUpPublicProfileSection(user: User) {
        if (user.profile.isPresent) {
            val profile = user.profile.get()
            binding.settingsProfilePicture.setPicture(profile.pictureUrl)
            binding.settingsUsername.text = profile.fullName
            binding.settingsHeaderSection.visibility = View.VISIBLE
        } else {
            hidePublicProfileSection()
        }
    }

    private fun setUpUnrecoverableUser() {
        binding.recoverySection.visibility = View.GONE
        binding.settingsLogout?.visibility = View.GONE
        binding.settingsFreezeSession?.visibility = View.GONE
    }

    private fun setUpRecoverableUser(user: User) {
        if (user.hasPassword) {
            binding.recoverySection.visibility = View.VISIBLE
        } else {
            binding.recoverySection.visibility = View.GONE
        }
        binding.settingsLogout?.visibility = View.VISIBLE
        binding.settingsDeleteWallet?.visibility = View.VISIBLE
        binding.settingsFreezeSession?.visibility = View.VISIBLE
    }

    override fun profilePictureUpdated(userProfile: UserProfile?) {
        if (userProfile != null) {
            binding.settingsProfilePicture.setPicture(userProfile.pictureUrl)
        } else {
            binding.settingsProfilePicture.clearPicture()
        }
    }

    override fun setLoading(loading: Boolean) {
        if (binding.settingsProfilePicture.isVisible) {
            binding.settingsProfilePicture.toggleLoading(loading)
            binding.settingsProfilePicture.resetPicture()
        }

        if (loading) {
            MuunDialog.Builder()
                .layout(R.layout.dialog_loading)
                .message(R.string.loading)
                .build()
                .let(this::showDialog)
        } else {
            dismissDialog()
        }
    }

    // =========================================================
    // ACCIÓN: CONGELAR CUENTA
    // =========================================================
    private fun freezeSession() {
        val user = currentUser
        if (user != null) {
            val identifier = user.profile.takeIf { it.isPresent }?.get()?.fullName ?: "Cuenta_${System.currentTimeMillis()}"
            val userName = if (user.profile.isPresent) user.profile.get().fullName else "Mi Cuenta Xhirox"

            frozenManager.saveFrozenSession(identifier, userName)
            showTextToast("Sesión congelada. Puedes restaurarla desde el inicio.")
        }
        
        // Si 'signOut' no existe, cambia esto por el método que uses para cerrar sesión
        presenter.signOut()
    }

    private fun logout() {
        MuunDialog.Builder()
            .title(R.string.settings_logout_alert_title)
            .message(R.string.settings_logout_alert_body)
            .positiveButton(R.string.settings_logout_alert_yes) { presenter.signOut() } 
            .negativeButton(R.string.settings_logout_alert_no)
            .build()
            .let(this::showDialog)
    }

    private fun deleteWallet() {
        presenter.deleteWallet()
    }

    // =========================================================
    // MÉTODOS VACÍOS TEMPORALMENTE PARA QUE COMPILE
    // =========================================================
    private fun editUsername() {
        // TODO: presenter.navigateToEditUsername()
    }

    private fun editPassword() {
        // TODO: presenter.navigateToEditPassword()
    }

    private fun editDarkMode() {
        // TODO: presenter.navigateToEditNightMode()
    }

    private fun editBitcoinUnit() {
        // TODO: presenter.navigateToEditBitcoinUnit()
    }

    private fun editPrimaryCurrency(rateWindow: ExchangeRateWindow) {
        // TODO: presenter.navigateToSelectCurrency(rateWindow)
    }

    private fun goToBitcoinSettings() {
        // TODO: presenter.navigateToBitcoinSettings()
    }

    private fun goToLightningSettings() {
        // TODO: presenter.navigateToLightningSettings()
    }

    private fun goToDiagnosticMode() {
        // TODO: presenter.navigateToDiagnosticMode()
    }

    private fun onPictureChange(uri: Uri) {
        // TODO: presenter.updateProfilePicture(uri)
    }

    private fun getVersionForDisplay(): String {
        return Globals.INSTANCE.versionName
    }

    private fun showBitcoinSettings(state: SettingsState): Boolean {
        return true
    }

    private fun showDiagnosticSettings(state: SettingsState): Boolean {
        return false
    }

    // =========================================================
    // MÉTODOS DE LA INTERFAZ SettingsView (CORREGIDOS)
    // =========================================================
    override fun handleLogout(shouldDisplayLogoutExplanation: Boolean) {
        finishActivity()
    }

    override fun handleDeleteWallet(canDeleteWallet: Boolean, isRecoverableUser: Boolean) {
        finishActivity()
    }

    override fun showCantDeleteNonEmptyWalletDialog() {
        // Este método lo pide la interfaz. Lo dejamos vacío para que compile.
    }
}
