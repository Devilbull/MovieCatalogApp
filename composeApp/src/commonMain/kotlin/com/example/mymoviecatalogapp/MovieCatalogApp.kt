package com.example.mymoviecatalogapp

import androidx.compose.runtime.Composable
import coil3.ImageLoader
import coil3.compose.setSingletonImageLoaderFactory
import coil3.network.ktor3.KtorNetworkFetcherFactory
import com.example.mymoviecatalogapp.di.appModule
import com.example.mymoviecatalogapp.ui.navigation.MovieCatalogNavigation
import org.koin.compose.KoinApplication

@Composable
fun MovieCatalogApp(){

    setSingletonImageLoaderFactory { context ->
        ImageLoader.Builder(context)
            .components {
               add(KtorNetworkFetcherFactory())
            }
            .build()

    }

    KoinApplication(application = {
        modules(appModule)
    }) {
        MovieCatalogNavigation(
            startDestination = "movieCatalog"
        )
    }
}