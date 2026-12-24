package com.example.gascucimotor.data.local

import android.content.Context
import com.example.gascucimotor.data.model.LoginResponse

/** Menyimpan access token, refresh token, dan data singkat pengguna yang sedang login. */
class TokenStore(context: Context) {
    private val prefs = context.getSharedPreferences("gascuci_auth", Context.MODE_PRIVATE)

    var accessToken: String?
        get() = prefs.getString("access", null)
        set(value) { prefs.edit().putString("access", value).apply() }

    var refreshToken: String?
        get() = prefs.getString("refresh", null)
        set(value) { prefs.edit().putString("refresh", value).apply() }

    var role: String?
        get() = prefs.getString("role", null)
        set(value) { prefs.edit().putString("role", value).apply() }

    var nama: String?
        get() = prefs.getString("nama", null)
        set(value) { prefs.edit().putString("nama", value).apply() }

    var userId: Int
        get() = prefs.getInt("uid", 0)
        set(value) { prefs.edit().putInt("uid", value).apply() }

    val isLoggedIn: Boolean
        get() = !refreshToken.isNullOrEmpty()

    fun saveLogin(res: LoginResponse) {
        prefs.edit()
            .putString("access", res.accessToken)
            .putString("refresh", res.refreshToken)
            .putString("role", res.user.role)
            .putString("nama", res.user.nama)
            .putInt("uid", res.user.id)
            .apply()
    }

    fun clear() {
        prefs.edit().clear().apply()
    }
}
