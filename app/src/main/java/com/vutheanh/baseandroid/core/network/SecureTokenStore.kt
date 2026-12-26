package com.vutheanh.baseandroid.core.network

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SecureTokenStore @Inject constructor(
    @ApplicationContext context: Context
) : TokenStore {
    private val preferences = EncryptedSharedPreferences.create(
        context,
        "base_android_tokens",
        MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build(),
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    override val accessToken: String?
        get() = preferences.getString(KEY_ACCESS, null)

    override val refreshToken: String?
        get() = preferences.getString(KEY_REFRESH, null)

    override fun save(accessToken: String?, refreshToken: String?) {
        preferences.edit()
            .putNullable(KEY_ACCESS, accessToken)
            .putNullable(KEY_REFRESH, refreshToken)
            .apply()
    }

    override fun clear() {
        preferences.edit().remove(KEY_ACCESS).remove(KEY_REFRESH).apply()
    }

    private fun android.content.SharedPreferences.Editor.putNullable(key: String, value: String?) = apply {
        if (value == null) remove(key) else putString(key, value)
    }

    private companion object {
        const val KEY_ACCESS = "access_token"
        const val KEY_REFRESH = "refresh_token"
    }
}
