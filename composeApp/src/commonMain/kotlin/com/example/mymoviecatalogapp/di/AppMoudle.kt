package com.example.mymoviecatalogapp.di

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.example.mymoviecatalogapp.data.api.AuthApi
import com.example.mymoviecatalogapp.data.api.MovieApi
import com.example.mymoviecatalogapp.data.db.AppDatabase
import com.example.mymoviecatalogapp.data.db.di.createDataStore
import com.example.mymoviecatalogapp.data.repository.AuthRepository
import com.example.mymoviecatalogapp.data.repository.AuthRepositoryImpl
import com.example.mymoviecatalogapp.data.repository.MovieRepository
import com.example.mymoviecatalogapp.data.repository.MovieRepositoryImpl
import com.example.mymoviecatalogapp.ui.screens.details.MovieDetailsViewModel
import com.example.mymoviecatalogapp.ui.screens.list.MovieCatalogListViewModel
import com.example.mymoviecatalogapp.ui.screens.login.LoginViewModel
import com.example.mymoviecatalogapp.ui.screens.profile.ProfileViewModel
import com.example.mymoviecatalogapp.ui.screens.signUp.SignUpViewModel
import de.jensklingenberg.ktorfit.Ktorfit
import io.ktor.client.HttpClient
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.core.module.dsl.viewModelOf
import org.koin.core.qualifier.named
import org.koin.dsl.module

val appModule = module {

/*   single<AppDatabase> {
        get<RoomDatabase.Builder<AppDatabase>>()
            .setDriver(BundledSQLiteDriver())
            .fallbackToDestructiveMigration(
                dropAllTables = TODO()
            )
            .build()
    }*/


    single {
        get<AppDatabase>().movieDao()
    }
    single<DataStore<Preferences>> {

        createDataStore()
    }

    single<AuthRepository> {
        AuthRepositoryImpl(
            authApi = get(),
            dataStore = get()
        )
    }

    single(qualifier = named("publicHttp")) {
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
                        println("HTTP_LOG_PUBLIC: $message")
                    }
                }
                level = LogLevel.BODY
            }
        }
    }

    single(qualifier = named("authHttp")) {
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
                        println("HTTP_LOG_AUTH: $message")
                    }
                }
                level = LogLevel.BODY
            }


            install(Auth) {
                bearer {
                    loadTokens {
                        val authRepository = get<AuthRepository>()
                        val token = authRepository.getToken()
                        if (token != null) {
                            BearerTokens(accessToken = token, refreshToken = "")
                        } else {
                            null
                        }
                    }
                }
            }
        }
    }

    single<MovieApi> {
        Ktorfit.Builder()
            .httpClient(get<HttpClient>(qualifier = named("authHttp")))
            .baseUrl("https://rma.finlab.rs/")
            .build()
            .create()
    }

    single<AuthApi> {
        Ktorfit.Builder()
            .httpClient(get<HttpClient>(qualifier = named("authHttp")))
            .baseUrl("https://rma.finlab.rs/")
            .build()
            .create()
    }

    // 3. Repository
    single<MovieRepository> {
        MovieRepositoryImpl(
                movieApi = get(),
                movieDao = get())
    }

    // 4. ViewModeli
    viewModelOf(::MovieCatalogListViewModel)
    viewModelOf(::MovieDetailsViewModel)
    viewModelOf(::LoginViewModel)
    viewModelOf(::SignUpViewModel)
    viewModelOf(::ProfileViewModel)
}