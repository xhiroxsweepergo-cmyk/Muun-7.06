package io.muun.apollo.presentation.ui.fragments.landing

import android.content.Context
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
        fun newInstance(): LandingFragment = LandingFragment()

        @JvmStatic
        fun newInstanceWithAnimation(): LandingFragment {
            val fragment = LandingFragment()
            fragment.arguments = Bundle().apply { putBoolean(ARG_SHOW_ANIMATION, true) }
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
            lottieView.setImageResource(R.drawable.wordmark_blue_beta_big_top)
            createWalletButton.setOnClickListener { onCreateWalletButtonClick() }
            recoverWalletButton.setOnClickListener { onRecoverWalletButtonClick() }
            
            setupSpinners()
            loadFrozenAccounts()
        }
    }

    private fun onCreateWalletButtonClick() {
        binding.createWalletButton.isEnabled = false
        presenter.startCreateWallet()
    }

    private fun onRecoverWalletButtonClick() {
        binding.recoverWalletButton.isEnabled = false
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
    // BARRA SUPERIOR Y GUARDADO DE VERSIÓN
    // =========================================================
    private fun setupSpinners() {
        // 1. VERSIONES OFICIALES DE MUUN
        val versiones = arrayOf("55.8", "55.9", "55.10", "56.0", "56.1")
        binding.spinnerVersionMuun.adapter = ArrayAdapter(
            requireContext(), 
            android.R.layout.simple_spinner_dropdown_item, 
            versiones
        )

        // GUARDAR LA VERSIÓN SELECCIONADA
        binding.spinnerVersionMuun.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                val versionElegida = versiones[position]
                val prefs = requireContext().getSharedPreferences("xhirox_prefs", Context.MODE_PRIVATE)
                prefs.edit().putString("version_elegida", versionElegida).apply()
            }
            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

        // 2. MARCAS DE TELÉFONO
        val marcas = arrayOf("Samsung", "Apple", "Xiaomi", "Motorola", "Huawei", "Google", "OnePlus", "Oppo", "Vivo", "Realme", "Nokia")
        binding.spinnerMarcaTelefono.adapter = ArrayAdapter(
            requireContext(), 
            android.R.layout.simple_spinner_dropdown_item, 
            marcas
        )

        // 3. PAÍSES
        val paises = arrayOf("Seleccionar País", "Argentina", "España", "México", "Colombia", "Chile", "EE.UU.", "Brasil", "Japón")
        binding.spinnerPais.adapter = ArrayAdapter(
            requireContext(), 
            android.R.layout.simple_spinner_dropdown_item, 
            paises
        )

        binding.spinnerPais.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                if (position > 0) obtenerIP(paises[position])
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
                        binding.txtIP.text = if (paisSeleccionado == "Local") "IP: $ipReal ($paisReal)" else "IP($paisSeleccionado): $ipReal"
                    }
                }
            } catch (e: Exception) {
                activity?.runOnUiThread { if (isAdded) binding.txtIP.text = "IP: Error" }
            }
        }
    }

    // =========================================================
    // CUENTAS CONGELADAS
    // =========================================================
    private fun loadFrozenAccounts() {
        val accounts = frozenManager.getFrozenSessions()
        val container = binding.frozenAccountsList
        val title = binding.txtFrozenTitle

        container.removeAllViews()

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
                    ).apply { setMargins(0, 0, 0, 8) }
                    
                    setOnClickListener { restoreFrozenAccount(account) }
                }
                container.addView(button)
            }
        } else {
            title.visibility = View.GONE
        }
    }

    private fun restoreFrozenAccount(account: FrozenSessionManager.FrozenAccount) {
        Toast.makeText(requireContext(), "Restaurando sesión de ${account.userName}...", Toast.LENGTH_SHORT).show()
        // presenter.startSessionWithPublicKey(account.publicKey)
    }
}
