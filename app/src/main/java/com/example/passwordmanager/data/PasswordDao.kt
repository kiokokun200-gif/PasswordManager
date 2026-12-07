
package com.example.passwordmanager.data

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface PasswordDao {

    @Query("SELECT * FROM password_entries ORDER BY site")
    fun observeAll(): LiveData<List<PasswordEntry>>

    @Insert
    suspend fun insert(entry: PasswordEntry)
}
