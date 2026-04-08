package com.example.mymoviecatalogapp

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "MyMovieCatalogApp",
    ) {
        MovieCatalogApp()
    }
}