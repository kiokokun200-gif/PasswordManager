
package com.example.passwordmanager.data

class PasswordRepository(
    private val dao: PasswordDao
) {

    val entries = dao.observeAll()

    suspend fun add(
        site: String,
        username: String,
        encryptedPassword: String
    ) {
        dao.insert(
            PasswordEntry(
                site = site,
                username = username,
                encryptedPassword = encryptedPassword
            )
        )
    }
}
