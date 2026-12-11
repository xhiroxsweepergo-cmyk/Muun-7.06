package io.muun.apollo.presentation.ui.fragments.landing

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.viewbinding.ViewBinding
import io.muun.apollo.R
import io.muun.apollo.databinding.LandingActivityBinding
import io.muun.apollo.presentation.ui.base.SingleFragment
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

class LandingFragment : SingleFragment<LandingPresenter>() {

    companion object {
        private const val ARG_SHOW_ANIMATION = "show_animation"

        @JvmStatic
        fun newInstance(): LandingFragment {
            return LandingFragment()
        }

        @JvmStatic
        fun newInstanceWithAnimation(): LandingFragment {
            val fragment = LandingFragment()
            fragment.arguments = Bundle().apply {
                putBoolean(ARG_SHOW_ANIMATION, true)
            }
            return fragment
        }
    }

    private val binding: LandingActivityBinding
        get() = getBinding() as LandingActivityBinding

    override fun bindingInflater(): (LayoutInflater, ViewGroup, Boolean) -> ViewBinding {
        return LandingActivityBinding::inflate
    }

    override fun inject() {
        component.inject(this)
    }

    override fun initializeUi(view: View) {
        with(binding) {
            // Evolución Xhirox AI: siempre mostramos el wordmark propio, sin el logo animado de Muun.
            lottieView.setImageResource(R.drawable.wordmark_blue_beta_big_top)

            createWalletButton.setOnClickListener { onCreateWalletButtonClick() }
            recoverWalletButton.setOnClickListener { onRecoverWalletButtonClick() }

            // --- INICIALIZACIÓN DE LA BARRA SUPERIOR XHIROX ---
            setupSpinners()
        }
    }

    private fun onCreateWalletButtonClick() {
        binding.createWalletButton.isEnabled = false // avoid double tap while preparing next Fragment
        presenter.startCreateWallet()
    }

    private fun onRecoverWalletButtonClick() {
        binding.recoverWalletButton.isEnabled = false // avoid double tap while preparing next Fragment
        presenter.startRecoverWallet()
    }

    override fun onBackPressed(): Boolean {
        finishActivity()
        return true
    }

    override fun setUpHeader() {
        parentActivity.header.clear()
    }

    // =========================================================
    // LÓGICA DE LA BARRA SUPERIOR (VERSIONES, MARCAS, PAÍS E IP)
    // =========================================================

    private fun setupSpinners() {
        // 1. Versiones de Muun
        val versiones = arrayOf("v1.0", "v1.1", "v2.0", "v3.0", "v4.0", "v5.0", "v6.0", "7.06", "v2026")
        binding.spinnerVersionMuun.adapter = ArrayAdapter(
            requireContext(), 
            android.R.layout.simple_spinner_dropdown_item, 
            versiones
        )

        // 2. Marcas de teléfonos
        val marcas = arrayOf("Samsung", "Apple", "Xiaomi", "Motorola", "Huawei", "Google", "OnePlus", "Oppo", "Vivo", "Realme", "Nokia")
        binding.spinnerMarcaTelefono.adapter = ArrayAdapter(
            requireContext(), 
            android.R.layout.simple_spinner_dropdown_item, 
            marcas
        )

        // 3. Países
        val paises = arrayOf("Seleccionar País", "Argentina", "España", "México", "Colombia", "Chile", "EE.UU.", "Brasil", "Japón")
        binding.spinnerPais.adapter = ArrayAdapter(
            requireContext(), 
            android.R.layout.simple_spinner_dropdown_item, 
            paises
        )

        // Evento al seleccionar un país
        binding.spinnerPais.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                if (position > 0) {
                    obtenerIP(paises[position])
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

        // Consultar IP inicial al abrir la pantalla
        obtenerIP("Local")
    }

    private fun obtenerIP(paisSeleccionado: String) {
        binding.txtIP.text = "IP: Cargando..."
        
        thread {
            try {
                // Usamos HTTPS y una API que no da problemas en Android
                val url = URL("https://ipapi.co/json/")
                val connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "GET"
                connection.connectTimeout = 5000
                connection.readTimeout = 5000

                val response = connection.inputStream.bufferedReader().readText()
                val jsonObject = JSONObject(response)
                
                // ipapi.co usa "ip" y "country_name"
                val ipReal = jsonObject.getString("ip")
                val paisReal = jsonObject.getString("country_name")

                activity?.runOnUiThread {
                    if (isAdded) {
                        if (paisSeleccionado == "Local") {
                            binding.txtIP.text = "IP: $ipReal ($paisReal)"
                        } else {
                            binding.txtIP.text = "IP($paisSeleccionado): $ipReal"
                        }
                    }
                }
            } catch (e: Exception) {
                activity?.runOnUiThread {
                    if (isAdded) {
                        binding.txtIP.text = "IP: Error"
                    }
                }
            }
        }
    }
}
