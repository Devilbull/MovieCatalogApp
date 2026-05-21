package com.example.mymoviecatalogapp.core.db


import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.mymoviecatalogapp.data.db.AppDatabase
import java.io.File

fun getDatabaseBuilder(): RoomDatabase.Builder<AppDatabase> {
    val appDir = File(System.getProperty("user.home"), ".rma")
    if (!appDir.exists()) appDir.mkdirs()
    val dbFile = File(appDir, "app_database.db")
    return Room.databaseBuilder<AppDatabase>(
        name = dbFile.absolutePath,
    )
}
