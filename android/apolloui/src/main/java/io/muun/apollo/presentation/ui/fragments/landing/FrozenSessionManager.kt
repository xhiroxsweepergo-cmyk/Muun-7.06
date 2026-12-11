package io.muun.apollo.presentation.ui.fragments.landing

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class FrozenSessionManager(context: Context) {
    private val prefs = context.getSharedPreferences("xhirox_frozen_sessions", Context.MODE_PRIVATE)

    // Guardar una cuenta congelada
    fun saveFrozenSession(publicKey: String, userName: String) {
        val currentList = getFrozenSessions().toMutableList()
        // Evitar duplicados
        if (currentList.none { it.publicKey == publicKey }) {
            currentList.add(FrozenAccount(publicKey, userName))
            val jsonArray = JSONArray()
            currentList.forEach { account ->
                val obj = JSONObject()
                obj.put("publicKey", account.publicKey)
                obj.put("userName", account.userName)
                jsonArray.put(obj)
            }
            prefs.edit().putString("accounts", jsonArray.toString()).apply()
        }
    }

    // Obtener todas las cuentas congeladas
    fun getFrozenSessions(): List<FrozenAccount> {
        val jsonString = prefs.getString("accounts", "[]") ?: "[]"
        val jsonArray = JSONArray(jsonString)
        val list = mutableListOf<FrozenAccount>()
        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)
            list.add(FrozenAccount(obj.getString("publicKey"), obj.getString("userName")))
        }
        return list
    }

    // Eliminar una cuenta (si se restaura o se borra)
    fun removeFrozenSession(publicKey: String) {
        val currentList = getFrozenSessions().filter { it.publicKey != publicKey }
        val jsonArray = JSONArray()
        currentList.forEach { account ->
            val obj = JSONObject()
            obj.put("publicKey", account.publicKey)
            obj.put("userName", account.userName)
            jsonArray.put(obj)
        }
        prefs.edit().putString("accounts", jsonArray.toString()).apply()
    }

    data class FrozenAccount(val publicKey: String, val userName: String)
}
