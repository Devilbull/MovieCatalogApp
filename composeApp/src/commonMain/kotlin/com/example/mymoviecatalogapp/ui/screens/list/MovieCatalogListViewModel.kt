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
        fetchGenres()
    }

    fun onIntent(intent: MovieCatalogListContract.Intent){
        when(intent){
            is MovieCatalogListContract.Intent.LoadMovies -> fetchMovies()
            is MovieCatalogListContract.Intent.LoadGenres -> fetchGenres()
            is MovieCatalogListContract.Intent.SearchChanged -> fetchMovies(intent.query)
            is MovieCatalogListContract.Intent.SortChanged -> fetchMovies(sort = intent.newSort)
            is MovieCatalogListContract.Intent.ClearFilters -> {
                _state.update {
                    it.copy(
                        query = null,
                        selectedGenreId = null,
                        yearFrom = 1920,
                        yearTo = 2026,
                        minRating = null,
                        sort = "Rating",
                        resetFiltersTrigger = it.resetFiltersTrigger + 1
                    )
                }
                fetchMovies(query = null, sort = "Rating")
            }
            is MovieCatalogListContract.Intent.GenreSelected -> {
                _state.update { it ->
                    val newId = if (it.selectedGenreId == intent.genreId){
                        null
                    }
                    else{
                        intent.genreId
                    }
                    it.copy(selectedGenreId = newId)
                }
            }
            is MovieCatalogListContract.Intent.ApplyFilters -> {
                _state.update {
                    it.copy(
                        yearTo = intent.yearTo,
                        yearFrom = intent.yearFrom,
                        minRating = intent.minRating
                    )

                }
                fetchMovies(
                    yearFrom = intent.yearFrom,
                    yearTo = intent.yearTo,
                    minRating = intent.minRating
                )
            }

        }

    }


    private fun fetchGenres(){
        viewModelScope.launch {
            try{
                val genres = movieRepository.fetchAllGenres()
                _state.update { it.copy(genres = genres) }
            }catch (e: Exception){
                _state.update { it.copy( error = e) }
            }
        }
    }

    private fun fetchMovies(
        query: String? = _state.value.query,
        sort: String = _state.value.sort,
        genreId: Int? = _state.value.selectedGenreId,
        minRating: Float? = _state.value.minRating,
        yearFrom: Int? = _state.value.yearFrom,
        yearTo: Int? = _state.value.yearTo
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

                val movies = movieRepository.fetchAllMovies(
                    query = query,
                    sortBy = sortBy,
                    sortOrder = sortOrder,
                    genreId = genreId,
                    minRating = minRating,
                    yearFrom = yearFrom,
                    yearTo = yearTo
                )
                _state.update {
                    it.copy(
                        movies=movies.items,
                        totalResults = movies.totalItems,
                        isLoading = false,
                        error = null)
                }

            }catch (e: Exception){
                _state.update { it.copy(isLoading = false, error = e) }
            }
        }
    }


}