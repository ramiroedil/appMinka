package com.example.likenotion.data.local

import android.content.Context
import androidx.room.Room

object DatabaseProvider {
    private lateinit var database: AppDatabase
    fun getDatabase(context: Context): AppDatabase {
        if (!::database.isInitialized) {
            database = Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "like_notion_db"
            )
                // elimina datos al cambiar version (solo para desarrollo)
                .fallbackToDestructiveMigration(false)
                .build()
        }
        return database
    }
}