package io.muun.apollo.presentation.ui.fragments.landing

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class FrozenSessionManager(context: Context) {
    private val prefs = context.getSharedPreferences("xhirox_frozen_sessions", Context.MODE_PRIVATE)

    fun saveFrozenSession(publicKey: String, userName: String) {
        val currentList = getFrozenSessions().toMutableList()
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

    fun removeFrozenSession(publicKey: String) {
        val currentList = getFrozenSessions().filter { it.publicKey != publicKey }
        saveList(currentList)
    }

    // NUEVO: Borrar todas las cuentas congeladas (para cuando eligen "Eliminar cuenta")
    fun clearAllSessions() {
        prefs.edit().remove("accounts").apply()
    }

    private fun saveList(list: List<FrozenAccount>) {
        val jsonArray = JSONArray()
        list.forEach { account ->
            val obj = JSONObject()
            obj.put("publicKey", account.publicKey)
            obj.put("userName", account.userName)
            jsonArray.put(obj)
        }
        prefs.edit().putString("accounts", jsonArray.toString()).apply()
    }

    data class FrozenAccount(val publicKey: String, val userName: String)
}
