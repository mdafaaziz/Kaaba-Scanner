package com.example.myapplication.util

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {

    private val pref: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    private val editor: SharedPreferences.Editor = pref.edit()

    companion object {
        private const val PREF_NAME = "kaaba_laundry_session"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_USERNAME = "username"
        private const val KEY_ROLE = "role"
        private const val KEY_REMEMBER_ME = "remember_me"
        private const val KEY_LOGIN_TIME = "login_time"

        const val ROLE_ADMIN = "Administrator"
        const val ROLE_PELANGGAN = "Pelanggan"
    }

    fun createLoginSession(username: String, role: String = ROLE_PELANGGAN, rememberMe: Boolean = true) {
        editor.putBoolean(KEY_IS_LOGGED_IN, true)
        editor.putString(KEY_USERNAME, username)
        editor.putString(KEY_ROLE, role)
        editor.putBoolean(KEY_REMEMBER_ME, rememberMe)
        editor.putLong(KEY_LOGIN_TIME, System.currentTimeMillis())
        editor.apply()
    }

    fun isLoggedIn(): Boolean {
        return pref.getBoolean(KEY_IS_LOGGED_IN, false)
    }

    fun isRememberMe(): Boolean {
        return pref.getBoolean(KEY_REMEMBER_ME, false)
    }

    fun getUsername(): String {
        return pref.getString(KEY_USERNAME, "") ?: ""
    }

    fun getRole(): String {
        return pref.getString(KEY_ROLE, ROLE_PELANGGAN) ?: ROLE_PELANGGAN
    }

    fun isAdmin(): Boolean {
        val role = getRole()
        val username = getUsername()
        return role.contains("Admin", ignoreCase = true) || username.equals("admin", ignoreCase = true)
    }

    fun logout() {
        val rememberMe = isRememberMe()
        val savedUsername = getUsername()
        editor.clear()
        if (rememberMe) {
            // Keep the username filled for convenience if rememberMe was true
            editor.putString(KEY_USERNAME, savedUsername)
            editor.putBoolean(KEY_REMEMBER_ME, true)
        }
        editor.apply()
    }
}
