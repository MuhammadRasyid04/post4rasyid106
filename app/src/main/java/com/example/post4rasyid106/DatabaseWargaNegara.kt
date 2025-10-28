package com.example.post4rasyid106

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [WargaNegara::class], version = 1, exportSchema = false)
abstract class DatabaseWargaNegara : RoomDatabase() {
    abstract fun wargaNegaraDao(): WargaNegaraDao

    companion object {
        @Volatile
        private var INSTANCE: DatabaseWargaNegara? = null

        fun getDatabase(context: Context): DatabaseWargaNegara{
            return INSTANCE ?: synchronized(this){
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    DatabaseWargaNegara::class.java,
                    "db_warga_negara"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}