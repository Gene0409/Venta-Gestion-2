package com.example.ventagestion2.data.remote

import android.content.Context

class SessionManager(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences("venta_gestion_session", Context.MODE_PRIVATE)

    var token: String?
        get() = preferences.getString(KEY_TOKEN, null)
        private set(value) {
            preferences.edit().apply {
                if (value.isNullOrBlank()) remove(KEY_TOKEN) else putString(KEY_TOKEN, value)
            }.apply()
        }

    fun guardarToken(value: String) { token = value }
    fun cerrarSesion() { token = null }

    companion object {
        private const val KEY_TOKEN = "jwt_token"
    }
}
