package com.example.mymoviecatalogapp.data.db.di

import com.example.mymoviecatalogapp.core.db.getDatabaseBuilder
import com.example.mymoviecatalogapp.data.db.AppDatabase
import com.example.mymoviecatalogapp.data.db.buildAppDatabase
import org.koin.dsl.module

actual fun databaseModule() = module {
    single<AppDatabase> {
        buildAppDatabase(
            builder = getDatabaseBuilder(
                context = get(),
            )
        )
    }
}