package com.example.mymoviecatalogapp.di

import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.first
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import com.example.mymoviecatalogapp.data.api.AuthApi
import com.example.mymoviecatalogapp.data.api.MovieApi
import com.example.mymoviecatalogapp.data.api.UserApi
import com.example.mymoviecatalogapp.data.db.AppDatabase
import com.example.mymoviecatalogapp.data.db.di.createDataStore
import com.example.mymoviecatalogapp.data.repository.AuthRepository
import com.example.mymoviecatalogapp.data.repository.AuthRepositoryImpl
import com.example.mymoviecatalogapp.data.repository.MovieRepository
import com.example.mymoviecatalogapp.data.repository.MovieRepositoryImpl
import com.example.mymoviecatalogapp.data.repository.QuizRepository
import com.example.mymoviecatalogapp.data.repository.QuizRepositoryImpl
import com.example.mymoviecatalogapp.ui.screens.details.MovieDetailsViewModel
import com.example.mymoviecatalogapp.ui.screens.list.MovieCatalogListViewModel
import com.example.mymoviecatalogapp.ui.screens.login.LoginViewModel
import com.example.mymoviecatalogapp.ui.screens.profile.ProfileViewModel
import com.example.mymoviecatalogapp.ui.screens.quiz.QuizViewModel
import com.example.mymoviecatalogapp.ui.screens.signUp.SignUpViewModel
import de.jensklingenberg.ktorfit.Ktorfit
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpResponseValidator
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.runBlocking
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
    single {
        get<AppDatabase>().quizScoreDao()
    }
    single<DataStore<Preferences>> {

        createDataStore()
    }

    single<AuthRepository> {
        AuthRepositoryImpl(
            authApi = get(),
            dataStore = get(),
            userApi = get(),
        )
    }

    single(qualifier = named("logoutSignal")) {
        MutableSharedFlow<Boolean>(extraBufferCapacity = 1)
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

            defaultRequest {

                val dataStore = get<DataStore<Preferences>>()

                val token = runBlocking {
                    dataStore.data.first()[stringPreferencesKey("auth_token")]
                }

                if (token != null) {
                    headers.append("Authorization", "Bearer $token")
                }
            }

            HttpResponseValidator {
                validateResponse { response ->
                    if (response.status == HttpStatusCode.Unauthorized) {
                        val dataStore = get<DataStore<Preferences>>()
                        val movieDao = get<com.example.mymoviecatalogapp.data.db.MovieDao>()
                        val logoutSignal = get<MutableSharedFlow<Boolean>>(qualifier = named("logoutSignal"))

                        dataStore.edit { it.clear() }
                        movieDao.clearFavAndWatchLater()

                        logoutSignal.tryEmit(true)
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
            .httpClient(get<HttpClient>(qualifier = named("publicHttp")))
            .baseUrl("https://rma.finlab.rs/")
            .build()
            .create()
    }

    single<UserApi> {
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
    single<QuizRepository> {
        QuizRepositoryImpl(
            quizScoreDao = get(),
        )
    }

    // 4. ViewModeli
    viewModelOf(::MovieCatalogListViewModel)
    viewModelOf(::MovieDetailsViewModel)
    viewModelOf(::LoginViewModel)
    viewModelOf(::SignUpViewModel)
    viewModelOf(::ProfileViewModel)
    viewModelOf(::QuizViewModel)

}