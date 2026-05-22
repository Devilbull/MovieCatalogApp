package com.example.mymoviecatalogapp

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import coil3.ImageLoader
import coil3.compose.setSingletonImageLoaderFactory
import coil3.network.ktor3.KtorNetworkFetcherFactory
import com.example.mymoviecatalogapp.data.repository.AuthRepository
import com.example.mymoviecatalogapp.ui.navigation.MovieCatalogNavigation
import org.koin.compose.koinInject

@Composable
fun MovieCatalogApp(){

    setSingletonImageLoaderFactory { context ->
        ImageLoader.Builder(context)
            .components {
               add(KtorNetworkFetcherFactory())
            }
            .build()

    }
    val authRepository: AuthRepository = koinInject()

    var startDestination by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        val token = authRepository.getToken()
        if (token != null) {
            startDestination = "movieCatalog"
        } else {
            startDestination = "start"
        }
    }

    if(startDestination == null){
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    }else{
        MovieCatalogNavigation(
            startDestination = startDestination!!
        )
    }


}