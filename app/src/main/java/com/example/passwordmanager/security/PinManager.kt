package com.example.passwordmanager.security
import kotlinx.coroutines.flow.first
import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.security.MessageDigest
import java.security.SecureRandom

private val Context.dataStore by preferencesDataStore(
    name = "pin_settings"
)

class PinManager(context: Context) {

    private val appContext = context.applicationContext

    private val pinHashKey = stringPreferencesKey("pin_hash")
    private val pinSaltKey = stringPreferencesKey("pin_salt")

    private fun hashPin(pin: String, salt: String): String {
        val bytes = (pin + salt).toByteArray(Charsets.UTF_8)

        return MessageDigest.getInstance("SHA-256")
            .digest(bytes)
            .joinToString("") { "%02x".format(it) }
    }

    suspend fun hasPin(): Boolean {
        val preferences = appContext.dataStore.data.first()

        return preferences[pinHashKey] != null
    }

    suspend fun savePin(pin: String) {
        val saltBytes = ByteArray(16)
        SecureRandom().nextBytes(saltBytes)

        val salt = saltBytes.joinToString("") {
            "%02x".format(it)
        }

        val hash = hashPin(pin, salt)

        appContext.dataStore.edit { preferences ->
            preferences[pinHashKey] = hash
            preferences[pinSaltKey] = salt
        }
    }

    suspend fun checkPin(pin: String): Boolean {
        val preferences = appContext.dataStore.data.first()

        val savedHash = preferences[pinHashKey] ?: return false
        val salt = preferences[pinSaltKey] ?: return false

        val enteredHash = hashPin(pin, salt)

        return MessageDigest.isEqual(
            savedHash.toByteArray(),
            enteredHash.toByteArray()
        )
    }
}