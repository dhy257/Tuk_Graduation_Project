package com.example.frontend.util

import android.content.Context
import android.os.Build
import android.util.Log
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

private const val EXPIRED_ALARM_CHECKED = "expired_alarm_checked"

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
        private const val USER_ID = "user_id"
        private const val USERNAME = "username"
        private const val USER_EMAIL = "user_email"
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


    // 로그인 정보 저장 (비밀번호 대신 ID, 유저이름, 이메일 저장)
    fun saveLoginInfo(id: Int, username: String, email: String) {
        prefs?.edit()?.apply {
            putInt(USER_ID, id)
            putString(USERNAME, username)
            putString(USER_EMAIL, email)
            putBoolean(USER_LOGGED_IN, true) // 로그인 상태 유지
            apply()
        }
    }

    // 저장된 로그인 정보 가져오기
    fun getLoginInfo(): Triple<Int?, String?, String?> {
        val id = prefs?.getInt(USER_ID, -1)?.takeIf { it != -1 }
        val username = prefs?.getString(USERNAME, null)
        val email = prefs?.getString(USER_EMAIL, null)
        return Triple(id, username, email)
    }

    //로그인 상태 확인
    fun isLoggedIn(): Boolean {
        val emailExists = prefs?.getString(USER_EMAIL, null) != null
        val isLoggedIn = prefs?.getBoolean(USER_LOGGED_IN, false) ?: false
        return emailExists && isLoggedIn
    }

    // 로그아웃 (저장된 유저 정보 삭제)
    fun clearLoginInfo() {
        prefs?.edit()?.apply {
            remove(USER_ID)
            remove(USERNAME)
            remove(USER_EMAIL)
            putBoolean(USER_LOGGED_IN, false) // 로그아웃 상태 false로 변경
            apply()
        }
    }


    fun saveAlarmChecked(checked: Boolean) {
        prefs?.edit()?.putBoolean(EXPIRED_ALARM_CHECKED, checked)?.apply()
    }
    fun isAlarmChecked(): Boolean {
        return prefs?.getBoolean(EXPIRED_ALARM_CHECKED, false) ?: false
    }

    fun setBoolean(key: String, value: Boolean) {
        prefs?.edit()?.putBoolean(key, value)?.apply()
    }

    fun getBoolean(key: String, defaultValue: Boolean): Boolean {
        return prefs?.getBoolean(key, defaultValue) ?: defaultValue
    }


}