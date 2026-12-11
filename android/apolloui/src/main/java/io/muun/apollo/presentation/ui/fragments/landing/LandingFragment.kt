package io.muun.apollo.presentation.ui.fragments.landing

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Toast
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

    private lateinit var frozenManager: FrozenSessionManager

    override fun bindingInflater(): (LayoutInflater, ViewGroup, Boolean) -> ViewBinding {
        return LandingActivityBinding::inflate
    }

    override fun inject() {
        component.inject(this)
    }

    override fun initializeUi(view: View) {
        frozenManager = FrozenSessionManager(requireContext())

        with(binding) {
            // Evolución Xhirox AI: siempre mostramos el wordmark propio, sin el logo animado de Muun.
            lottieView.setImageResource(R.drawable.wordmark_blue_beta_big_top)

            createWalletButton.setOnClickListener { onCreateWalletButtonClick() }
            recoverWalletButton.setOnClickListener { onRecoverWalletButtonClick() }

            // Inicializamos los selectores de la barra superior
            setupSpinners()
            
            // Cargamos las cuentas congeladas
            loadFrozenAccounts() 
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
        val versiones = arrayOf("v1.0", "v1.1", "v2.0", "v3.0", "v4.0", "v5.0", "v6.0", "7.06", "v2026")
        binding.spinnerVersionMuun.adapter = ArrayAdapter(
            requireContext(), 
            android.R.layout.simple_spinner_dropdown_item, 
            versiones
        )

        val marcas = arrayOf("Samsung", "Apple", "Xiaomi", "Motorola", "Huawei", "Google", "OnePlus", "Oppo", "Vivo", "Realme", "Nokia")
        binding.spinnerMarcaTelefono.adapter = ArrayAdapter(
            requireContext(), 
            android.R.layout.simple_spinner_dropdown_item, 
            marcas
        )

        val paises = arrayOf("Seleccionar País", "Argentina", "España", "México", "Colombia", "Chile", "EE.UU.", "Brasil", "Japón")
        binding.spinnerPais.adapter = ArrayAdapter(
            requireContext(), 
            android.R.layout.simple_spinner_dropdown_item, 
            paises
        )

        binding.spinnerPais.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                if (position > 0) {
                    obtenerIP(paises[position])
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

        obtenerIP("Local")
    }

    private fun obtenerIP(paisSeleccionado: String) {
        binding.txtIP.text = "IP: Cargando..."
        
        thread {
            try {
                val url = URL("https://ipapi.co/json/")
                val connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "GET"
                connection.connectTimeout = 5000
                connection.readTimeout = 5000

                val response = connection.inputStream.bufferedReader().readText()
                val jsonObject = JSONObject(response)
                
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

    // =========================================================
    // LÓGICA DE CUENTAS CONGELADAS
    // =========================================================

    private fun loadFrozenAccounts() {
        val accounts = frozenManager.getFrozenSessions()
        val container = binding.frozenAccountsList
        val title = binding.txtFrozenTitle

        container.removeAllViews() // Limpiar vista

        if (accounts.isNotEmpty()) {
            title.visibility = View.VISIBLE
            
            accounts.forEach { account ->
                val button = Button(requireContext()).apply {
                    text = "Restaurar: ${account.userName}"
                    setBackgroundColor(0xFF2C2C2C.toInt()) 
                    setTextColor(0xFFFFFFFF.toInt())
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply {
                        setMargins(0, 0, 0, 8)
                    }
                    
                    setOnClickListener {
                        restoreFrozenAccount(account)
                    }
                }
                container.addView(button)
            }
        } else {
            title.visibility = View.GONE
        }
    }

    private fun restoreFrozenAccount(account: FrozenSessionManager.FrozenAccount) {
        // AQUÍ ESTÁ EL TRUCO: En lugar de pedir contraseña, le decimos al Presenter 
        // que restaure la sesión directamente usando la Public Key guardada.
        
        // NOTA: Debes buscar el método exacto en tu LandingPresenter o SessionRepository.
        // Normalmente en Muun se usa algo como:
        // presenter.restoreSession(account.publicKey)
        
        // Por ahora, solo mostraremos un Toast para probar que el botón funciona:
        Toast.makeText(
            requireContext(), 
            "Restaurando cuenta: ${account.userName}", 
            Toast.LENGTH_SHORT
        ).show()
    }
}
