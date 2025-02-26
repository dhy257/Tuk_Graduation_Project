package com.example.frontend.utils

import android.content.Context
import android.os.Build
import android.util.Log
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class SecurePreferences private constructor(context: Context) {
    private val prefs = if (isPreviewMode()) {
        null //프리뷰 환경에서는 SharedPreferences를 사용하지 않음
    } else {
        try {
            EncryptedSharedPreferences.create(
                context.applicationContext,
                PREFS_NAME,
                MasterKey.Builder(context.applicationContext)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build(),
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        } catch (e: Exception) {
            Log.e("SecurePreferences", "AndroidKeyStore 사용 불가: ${e.message}")
            null
        }
    }

    companion object {
        private const val PREFS_NAME = "secure_prefs"
        private const val USER_EMAIL = "user_email"
        private const val USER_PASSWORD = "user_password"
        private const val USER_LOGGED_IN = "user_logged_in"

        @Volatile
        private var instance: SecurePreferences? = null

        fun getInstance(context: Context): SecurePreferences {
            return instance ?: synchronized(this) {
                instance ?: SecurePreferences(context.applicationContext).also { instance = it }
            }
        }

        //프리뷰 환경인지
        private fun isPreviewMode(): Boolean {
            return Build.FINGERPRINT == "robolectric" || Build.BRAND.contains("generic", ignoreCase = true)
        }
    }

    //로그인 정보 저장
    fun saveLoginInfo(email: String, password: String) {
        prefs?.edit()?.apply {
            putString(USER_EMAIL, email)
            putString(USER_PASSWORD, password)
            putBoolean(USER_LOGGED_IN, true)
            apply()
        }
    }

    //저장된 로그인 정보 가져오기
    fun getLoginInfo(): Pair<String?, String?> {
        val email = prefs?.getString(USER_EMAIL, null)
        val password = prefs?.getString(USER_PASSWORD, null)
        return Pair(email, password)
    }

    //로그인 상태 확인
    fun isLoggedIn(): Boolean {
        val emailExists = prefs?.getString(USER_EMAIL, null) != null
        val isLoggedIn = prefs?.getBoolean(USER_LOGGED_IN, false) ?: false
        return emailExists && isLoggedIn
    }

    //로그아웃 (정보 삭제)
    fun clearLoginInfo() {
        prefs?.edit()?.apply {
            remove(USER_EMAIL)
            remove(USER_PASSWORD)
            putBoolean(USER_LOGGED_IN, false) // 로그아웃 상태 유지
            apply()
        }
    }
}