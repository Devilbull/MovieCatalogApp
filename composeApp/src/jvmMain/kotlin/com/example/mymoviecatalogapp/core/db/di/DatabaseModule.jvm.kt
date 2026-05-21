package com.example.mymoviecatalogapp.data.db.di

import com.example.mymoviecatalogapp.data.db.AppDatabase
import com.example.mymoviecatalogapp.data.db.buildAppDatabase
import com.example.mymoviecatalogapp.core.db.getDatabaseBuilder
import org.koin.core.module.Module
import org.koin.dsl.module

actual fun databaseModule(): Module = module {
    single<AppDatabase> {
        buildAppDatabase(builder = getDatabaseBuilder())
    }
}
