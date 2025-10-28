package com.example.post4rasyid106

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update


@Dao
interface WargaNegaraDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insert(warga: WargaNegara)

    @Update
    fun update(warga: WargaNegara)

    @Delete
    fun delete(warga: WargaNegara)

    @Query("DELETE FROM warga_negara")
    fun deleteAll()

    @Query("SELECT * FROM warga_negara ORDER BY id ASC")
    fun getAllWarga(): LiveData<List<WargaNegara>>
}