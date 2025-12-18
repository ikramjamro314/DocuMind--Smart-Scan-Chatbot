package com.example.documind.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.documind.data.local.DAO.DocumentDao
import com.example.documind.data.local.DAO.ProfileDao
import com.example.documind.data.local.model.Document
import com.example.documind.data.local.model.SavedProfileData

@Database(entities = [SavedProfileData::class, Document:: class], version = 3, exportSchema = true)
abstract class AppDatabase: RoomDatabase(){
    abstract fun profileDao(): ProfileDao
    abstract fun docDao(): DocumentDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS Document (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        title TEXT NOT NULL,
                        txt TEXT NOT NULL,
                        createdAt TEXT NOT NULL
                    )
                """.trimIndent())

            }
        }
    }
}