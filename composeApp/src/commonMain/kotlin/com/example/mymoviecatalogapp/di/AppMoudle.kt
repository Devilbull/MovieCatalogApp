package com.example.mymoviecatalogapp.di

import com.example.mymoviecatalogapp.data.api.MovieApi
import com.example.mymoviecatalogapp.data.repository.MovieRepository
import com.example.mymoviecatalogapp.data.repository.MovieRepositoryImpl
import com.example.mymoviecatalogapp.ui.screens.details.MovieDetailsViewModel
import com.example.mymoviecatalogapp.ui.screens.list.MovieCatalogListViewModel
import com.example.mymoviecatalogapp.ui.screens.login.LoginViewModel
import com.example.mymoviecatalogapp.ui.screens.signUp.SignUpViewModel
import de.jensklingenberg.ktorfit.Ktorfit
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import io.github.aakira.napier.Napier

val appModule = module {


    single {
        HttpClient {
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    isLenient = true
                    encodeDefaults = true
                })
            }

            install(Logging) {
                logger = object : Logger {
                    override fun log(message: String) {
                        println("HTTP_LOG: $message")
                    }
                }
                level = LogLevel.BODY
            }
        }


    }

    single<MovieApi> {
        Ktorfit.Builder()
            .httpClient(get<HttpClient>())
            .baseUrl("https://rma.finlab.rs/")
            .build()
            .create()
    }

    // 3. Repository
    single<MovieRepository> {
        MovieRepositoryImpl(get())
    }

    // 4. ViewModeli
    viewModelOf(::MovieCatalogListViewModel)
    viewModelOf(::MovieDetailsViewModel)
    viewModelOf(::LoginViewModel)
    viewModelOf(::SignUpViewModel)
}