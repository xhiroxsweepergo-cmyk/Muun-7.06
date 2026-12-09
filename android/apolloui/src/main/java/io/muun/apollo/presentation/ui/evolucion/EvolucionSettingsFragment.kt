package io.muun.apollo.presentation.ui.evolucion

import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.viewbinding.ViewBinding
import io.muun.apollo.R
import io.muun.apollo.data.external.Globals
import io.muun.apollo.databinding.FragmentEvolucionSettingsBinding
import io.muun.apollo.presentation.ui.activity.extension.MuunDialog
import io.muun.apollo.presentation.ui.base.SingleFragment
import io.muun.apollo.presentation.ui.utils.getColorCompat
import io.muun.apollo.presentation.ui.view.MuunEditText
import io.muun.apollo.presentation.ui.view.MuunHeader
import java.util.Locale

/**
 * Local customization panel for this build. All the values are stored on this device only.
 */
class EvolucionSettingsFragment : SingleFragment<EvolucionSettingsPresenter>(),
    EvolucionSettingsView {

    private val binding: FragmentEvolucionSettingsBinding
        get() = getBinding() as FragmentEvolucionSettingsBinding

    override fun bindingInflater(): (LayoutInflater, ViewGroup, Boolean) -> ViewBinding =
        FragmentEvolucionSettingsBinding::inflate

    override fun inject() {
        component.inject(this)
    }

    override fun setUpHeader() {
        parentActivity.header.apply {
            showTitle(R.string.evolucion_settings_title)
            setNavigation(MuunHeader.Navigation.BACK)
        }
    }

    override fun initializeUi(view: View?) {
        super.initializeUi(view)

        binding.evolucionCountry.setOnClickListener { showCountryDialog() }

        binding.evolucionVersion.setOnClickListener {
            showInputDialog(
                getString(R.string.evolucion_version),
                presenter.versionLabel(),
                R.string.evolucion_version_hint,
            ) { value -> presenter.setVersionLabel(value) }
        }

        binding.evolucionDevice.setOnClickListener {
            showInputDialog(
                getString(R.string.evolucion_device_model),
                presenter.deviceModel(),
                R.string.evolucion_device_model_hint,
            ) { value -> presenter.setDeviceModel(value) }
        }

        refresh()
    }

    private fun refresh() {
        binding.evolucionRealVersion.text = getString(
            R.string.evolucion_real_version,
            Globals.INSTANCE.versionName,
        )

        binding.evolucionCountry.setDescription(
            displayCountryName().ifEmpty { getString(R.string.evolucion_not_set) }
        )

        binding.evolucionVersion.setDescription(
            presenter.versionLabel().ifEmpty { getString(R.string.evolucion_not_set) }
        )

        binding.evolucionDevice.setDescription(
            presenter.deviceModel().ifEmpty { getString(R.string.evolucion_not_set) }
        )
    }

    private fun displayCountryName(): String {
        val code = presenter.countryCode()

        return if (code.isEmpty()) {
            ""
        } else {
            Locale("", code).getDisplayCountry(Locale.getDefault())
        }
    }

    private fun showInputDialog(
        title: String,
        currentValue: String,
        hintRes: Int,
        onSave: (String) -> Unit,
    ) {
        val dialog = MuunDialog.Builder()
            .layout(R.layout.dialog_evolucion_input) { view, alertDialog ->
                view.findViewById<TextView>(R.id.dialog_title).apply {
                    text = title
                    visibility = View.VISIBLE
                }

                val input = view.findViewById<MuunEditText>(R.id.evolucion_input)
                input.setHint(hintRes)
                input.setText(currentValue)
                input.setSelection(input.text?.length ?: 0)

                view.findViewById<TextView>(R.id.evolucion_positive).setOnClickListener {
                    onSave(input.text?.toString()?.trim().orEmpty())
                    alertDialog.dismiss()
                    refresh()
                }

                view.findViewById<TextView>(R.id.evolucion_negative).setOnClickListener {
                    alertDialog.dismiss()
                }
            }
            .build()

        showDialog(dialog)
    }

    private fun showCountryDialog() {
        val defaultLocale = Locale.getDefault()

        val countries = Locale.getISOCountries()
            .map { code -> code to Locale("", code).getDisplayCountry(defaultLocale) }
            .filter { (_, name) -> name.isNotEmpty() }
            .sortedBy { (_, name) -> name.lowercase(defaultLocale) }

        val dialog = MuunDialog.Builder()
            .layout(R.layout.dialog_evolucion_list) { view, alertDialog ->
                view.findViewById<TextView>(R.id.dialog_title).apply {
                    text = getString(R.string.evolucion_country)
                    visibility = View.VISIBLE
                }

                view.findViewById<TextView>(R.id.evolucion_negative).setOnClickListener {
                    alertDialog.dismiss()
                }

                val itemPadding = (16 * resources.displayMetrics.density).toInt()
                val container = view.findViewById<LinearLayout>(R.id.evolucion_options_container)

                countries.forEach { (code, name) ->
                    val item = TextView(requireContext())
                    item.text = name
                    item.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
                    item.setTextColor(requireContext().getColorCompat(R.color.text_primary_color))
                    item.setPadding(itemPadding, itemPadding, itemPadding, itemPadding)
                    item.setOnClickListener {
                        presenter.setCountryCode(code)
                        alertDialog.dismiss()
                        refresh()
                    }

                    container.addView(item)
                }
            }
            .build()

        showDialog(dialog)
    }
}
