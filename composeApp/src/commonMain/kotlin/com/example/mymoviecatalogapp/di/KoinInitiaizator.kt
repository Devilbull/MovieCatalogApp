package com.example.mymoviecatalogapp.di

import com.example.mymoviecatalogapp.data.db.di.databaseModule
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration


fun initKoin(config: KoinAppDeclaration? = null): KoinApplication {
    return startKoin {
        config?.invoke(this)
        modules(
            databaseModule(),
            appModule
        )
    }
}
