package com.hanoipetadoption.core.utils

import android.content.Context
import android.content.SharedPreferences

/**
 * Quản lý lưu trữ trạng thái đăng nhập và thông tin người dùng
 */
object UserPreferences {
    private const val PREF_NAME = "hpa_user_prefs"
    private const val KEY_IS_LOGGED_IN = "is_logged_in"
    private const val KEY_USER_NAME = "user_name"
    private const val KEY_USER_EMAIL = "user_email"
    private const val KEY_USER_ROLE = "user_role" // "ADMIN" hoặc "USER"

    private fun getPreferences(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    /**
     * Kiểm tra người dùng đã đăng nhập hay chưa
     */
    fun isLoggedIn(context: Context): Boolean {
        return getPreferences(context).getBoolean(KEY_IS_LOGGED_IN, false)
    }

    /**
     * Cập nhật trạng thái đăng nhập
     */
    fun setLoggedIn(context: Context, isLoggedIn: Boolean) {
        getPreferences(context).edit().putBoolean(KEY_IS_LOGGED_IN, isLoggedIn).apply()
    }

    /**
     * Kiểm tra người dùng có quyền Admin (Quản trị viên) hay không
     */
    fun isAdmin(context: Context): Boolean {
        return getRole(context).equals("ADMIN", ignoreCase = true)
    }

    fun getRole(context: Context): String {
        return getPreferences(context).getString(KEY_USER_ROLE, "ADMIN") ?: "ADMIN" // Mặc định là ADMIN cho demo
    }

    fun setRole(context: Context, role: String) {
        getPreferences(context).edit().putString(KEY_USER_ROLE, role).apply()
    }

    fun getUserName(context: Context): String {
        return getPreferences(context).getString(KEY_USER_NAME, "Ngô Khánh Hưng") ?: "Ngô Khánh Hưng"
    }

    fun setUserName(context: Context, name: String) {
        getPreferences(context).edit().putString(KEY_USER_NAME, name).apply()
    }

    fun getUserEmail(context: Context): String {
        return getPreferences(context).getString(KEY_USER_EMAIL, "ngohung0231@gmail.com") ?: "ngohung0231@gmail.com"
    }

    fun setUserEmail(context: Context, email: String) {
        getPreferences(context).edit().putString(KEY_USER_EMAIL, email).apply()
    }
}

