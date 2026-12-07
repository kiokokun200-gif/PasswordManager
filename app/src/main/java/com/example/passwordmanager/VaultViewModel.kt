package com.example.passwordmanager

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.passwordmanager.data.AppDatabase
import com.example.passwordmanager.data.PasswordRepository
import com.example.passwordmanager.security.PasswordCipher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class VaultViewModel(application: Application) :
    AndroidViewModel(application) {

    private val repository = PasswordRepository(
        AppDatabase.get(application).passwordDao()
    )

    private val cipher = PasswordCipher()

    val entries = repository.entries

    fun addEntry(
        site: String,
        username: String,
        password: String,
        onComplete: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                try {
                    val encryptedPassword = cipher.encrypt(password)

                    repository.add(
                        site = site,
                        username = username,
                        encryptedPassword = encryptedPassword
                    )

                    true
                } catch (e: Exception) {
                    false
                }
            }

            onComplete(result)
        }
    }

    fun decryptPassword(encryptedPassword: String): String {
        return try {
            cipher.decrypt(encryptedPassword)
        } catch (e: Exception) {
            ""
        }
    }
}