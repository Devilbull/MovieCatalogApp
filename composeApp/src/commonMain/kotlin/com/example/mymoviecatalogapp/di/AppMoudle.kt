package com.example.mymoviecatalogapp.di

import com.example.mymoviecatalogapp.data.repository.MovieRepository
import com.example.mymoviecatalogapp.data.repository.MovieRepositoryImpl
import com.example.mymoviecatalogapp.ui.screens.list.MovieCatalogListViewModel
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val appModule = module {
    single<MovieRepository> { MovieRepositoryImpl() }

    viewModelOf(::MovieCatalogListViewModel)
}