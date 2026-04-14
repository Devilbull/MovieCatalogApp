package com.example.mymoviecatalogapp.ui.screens.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mymoviecatalogapp.data.repository.MovieRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MovieCatalogListViewModel(
    private val movieRepository: MovieRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(MovieCatalogListContract.UiState())
    val state = _state.asStateFlow()

    init {
        onIntent(MovieCatalogListContract.Intent.LoadMovies)

    }

    fun onIntent(intent: MovieCatalogListContract.Intent){
        when(intent){
            is MovieCatalogListContract.Intent.LoadMovies -> fetchMovies()
            is MovieCatalogListContract.Intent.SearchChanged -> fetchMovies(intent.query)
            is MovieCatalogListContract.Intent.ClearFilters ->  fetchMovies(query = null, sort = "Rating")
            is MovieCatalogListContract.Intent.SortChanged -> fetchMovies(sort = intent.newSort)
        }

    }




    private fun fetchMovies(
        query: String? = _state.value.query,
        sort: String = _state.value.sort
    ){
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, query = query, sort = sort) }

            try{
                val (sortBy, sortOrder) = when (sort) {
                    "Rating" -> "imdb_rating" to "desc"
                    "Popularity" -> "imdb_votes" to "desc"
                    "Year" -> "year" to "desc"
                    "Title" -> "title" to "asc"
                    else -> "imdb_rating" to "desc"
                }

                val movies = movieRepository.fetchAllMovies(query = query, sortBy = sortBy, sortOrder = sortOrder)
                _state.update {
                    it.copy( movies=movies, isLoading = false, error = null)
                }

            }catch (e: Exception){
                _state.update { it.copy(isLoading = false, error = e) }
            }
        }
    }


}