package com.example.mymoviecatalogapp

import androidx.compose.runtime.Composable
import com.example.mymoviecatalogapp.di.appModule
import com.example.mymoviecatalogapp.ui.navigation.MovieCatalogNavigation
import org.koin.compose.KoinApplication

@Composable
fun MovieCatalogApp(){
    KoinApplication(application = {
        modules(appModule)
    }) {
        MovieCatalogNavigation(
            startDestination = "movieCatalog"
        )
    }
}