package com.example.mymoviecatalogapp

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.example.mymoviecatalogapp.di.appModule
import com.example.mymoviecatalogapp.di.initKoin

fun main() = application {
    initKoin()
    Window(
        onCloseRequest = ::exitApplication,
        title = "MyMovieCatalogApp",
    ) {
        MovieCatalogApp()
    }
}