package com.eshopmine.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.eshopmine.app.model.Role
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeyTemplates
import com.google.crypto.tink.RegistryConfiguration
import com.google.crypto.tink.aead.AeadConfig
import com.google.crypto.tink.integration.android.AndroidKeysetManager
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.nio.charset.StandardCharsets
import java.util.Base64
import javax.inject.Inject
import javax.inject.Singleton

private val Context.authDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "eshopmine_auth_store",
)

interface TokenStore {
    suspend fun getActiveToken(): String?
    fun getActiveTokenSync(): String?
    suspend fun getActiveRole(): Role
    suspend fun hasNormalToken(): Boolean
    suspend fun saveToken(token: String, isAdmin: Boolean)
    fun saveTokenSync(token: String, isAdmin: Boolean)
    suspend fun clearAll()
    fun clearAllSync()
}

@Singleton
class EncryptedTokenStore @Inject constructor(
    @ApplicationContext private val context: Context,
) : TokenStore {

    private val lock = Any()

    @Volatile
    private var adminToken: String? = null

    @Volatile
    private var cachedNormalToken: String? = null

    @Volatile
    private var normalTokenLoaded: Boolean = false

    private val aead: Aead by lazy {
        AeadConfig.register()
        val keysetHandle = AndroidKeysetManager.Builder()
            .withSharedPref(context, KEYSET_PREFS_NAME, KEYSET_ALIAS)
            .withKeyTemplate(KeyTemplates.get("AES256_GCM"))
            .withMasterKeyUri(MASTER_KEY_URI)
            .build()
            .keysetHandle
        keysetHandle.getPrimitive(RegistryConfiguration.get(), Aead::class.java)
    }

    override suspend fun getActiveToken(): String? {
        adminToken?.let { return it }
        return ensureNormalTokenLoaded()
    }

    override fun getActiveTokenSync(): String? {
        adminToken?.let { return it }
        if (normalTokenLoaded) return cachedNormalToken
        return runBlocking { ensureNormalTokenLoaded() }
    }

    override suspend fun getActiveRole(): Role =
        if (adminToken != null) Role.ADMIN else Role.NORMAL

    override suspend fun hasNormalToken(): Boolean =
        !ensureNormalTokenLoaded().isNullOrBlank()

    override suspend fun saveToken(token: String, isAdmin: Boolean) {
        if (isAdmin) {
            synchronized(lock) {
                adminToken = token
            }
        } else {
            val encrypted = encryptToken(token)
            context.authDataStore.edit { prefs ->
                prefs[ENCRYPTED_NORMAL_TOKEN_KEY] = encrypted
            }
            synchronized(lock) {
                adminToken = null
                cachedNormalToken = token
                normalTokenLoaded = true
            }
        }
    }

    override fun saveTokenSync(token: String, isAdmin: Boolean) {
        if (isAdmin) {
            synchronized(lock) {
                adminToken = token
            }
        } else {
            runBlocking { saveToken(token, isAdmin = false) }
        }
    }

    override suspend fun clearAll() {
        synchronized(lock) {
            adminToken = null
            cachedNormalToken = null
            normalTokenLoaded = true
        }
        runCatching {
            context.authDataStore.edit { prefs ->
                prefs.remove(ENCRYPTED_NORMAL_TOKEN_KEY)
            }
        }
    }

    override fun clearAllSync() {
        runBlocking { clearAll() }
    }

    private suspend fun ensureNormalTokenLoaded(): String? {
        if (normalTokenLoaded) return cachedNormalToken

        val rawCipherText = runCatching {
            context.authDataStore.data.first()[ENCRYPTED_NORMAL_TOKEN_KEY]
        }.getOrNull()

        val decrypted = if (!rawCipherText.isNullOrBlank()) {
            decryptTokenOrClear(rawCipherText)
        } else {
            null
        }

        synchronized(lock) {
            if (!normalTokenLoaded) {
                cachedNormalToken = decrypted
                normalTokenLoaded = true
            }
            return cachedNormalToken
        }
    }

    private fun encryptToken(plainToken: String): String {
        val cipherBytes = aead.encrypt(
            plainToken.toByteArray(StandardCharsets.UTF_8),
            ASSOCIATED_DATA,
        )
        return Base64.getEncoder().encodeToString(cipherBytes)
    }

    private suspend fun decryptTokenOrClear(encodedCipherText: String): String? {
        return try {
            val cipherBytes = Base64.getDecoder().decode(encodedCipherText)
            val plainBytes = aead.decrypt(cipherBytes, ASSOCIATED_DATA)
            String(plainBytes, StandardCharsets.UTF_8).takeIf { it.isNotBlank() }
        } catch (_: Exception) {
            // Backup restore or invalidated Keystore key: wipe unreadable token cleanly.
            runCatching {
                context.authDataStore.edit { prefs ->
                    prefs.remove(ENCRYPTED_NORMAL_TOKEN_KEY)
                }
            }
            null
        }
    }

    companion object {
        private val ENCRYPTED_NORMAL_TOKEN_KEY = stringPreferencesKey("encrypted_normal_token")
        private const val KEYSET_PREFS_NAME = "eshopmine_tink_keyset_prefs"
        private const val KEYSET_ALIAS = "eshopmine_master_keyset"
        private const val MASTER_KEY_URI = "android-keystore://eshopmine_master_key"
        private val ASSOCIATED_DATA = "eshopmine_jwt_v1".toByteArray(StandardCharsets.UTF_8)
    }
}
