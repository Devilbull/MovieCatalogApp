package com.example.mymoviecatalogapp.ui.screens.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mymoviecatalogapp.data.db.toMovieItem
import com.example.mymoviecatalogapp.data.repository.MovieRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.launch

class MovieCatalogListViewModel(
    private val movieRepository: MovieRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(MovieCatalogListContract.UiState())
    val state = _state.asStateFlow()

    private var fetchedMovies: kotlinx.coroutines.Job? = null

    private fun setState(reducer: MovieCatalogListContract.UiState.() -> MovieCatalogListContract.UiState) {
        _state.getAndUpdate(reducer)
    }
    private val events = MutableSharedFlow<MovieCatalogListContract.Intent>()
    fun setEvent(event: MovieCatalogListContract.Intent) = viewModelScope.launch {
        events.emit(event)
    }

    init {
        observeEvents()
        setEvent(MovieCatalogListContract.Intent.LoadMovies)
        setEvent(MovieCatalogListContract.Intent.LoadGenres)
        viewModelScope.launch(Dispatchers.IO) {
            kotlinx.coroutines.delay(1000)
            movieRepository.backgroundFetchingRestOfMovies()
        }
    }


    private fun observeEvents() {
        viewModelScope.launch {
            events.collect {
                intent ->
                when(intent){
                    is MovieCatalogListContract.Intent.LoadMovies -> fetchMovies()
                    is MovieCatalogListContract.Intent.LoadGenres -> fetchGenres()
                    is MovieCatalogListContract.Intent.SearchChanged -> {
                        setState { copy(query = intent.query) }
                        fetchMovies()
                    }
                    is MovieCatalogListContract.Intent.SortChanged -> {
                        setState { copy(sort = intent.newSort) }
                        fetchMovies()
                    }
                    is MovieCatalogListContract.Intent.ClearFilters -> clearMovieFilters()
                    is MovieCatalogListContract.Intent.GenreSelected -> {
                        selectedGenre(genreId = intent.genreId)
                        fetchMovies()
                    }
                    is MovieCatalogListContract.Intent.ApplyFilters -> applyMovieFilters(intent)
                }
            }
        }
    }

    private fun clearMovieFilters() {
        setState {
            copy(
                query = null,
                selectedGenreId = null,
                yearFrom = 1920,
                yearTo = 2026,
                minRating = null,
                sort = "Rating",
                resetFiltersTrigger = resetFiltersTrigger + 1
            )
        }
        fetchMovies()
    }

    private fun selectedGenre(genreId: Int){
        setState {
            val newId = if (selectedGenreId == genreId){
                null
            }else {
                genreId
            }
            copy(selectedGenreId = newId)
        }
    }
    private  fun applyMovieFilters(intent: MovieCatalogListContract.Intent.ApplyFilters){
        setState {
            copy(
                yearTo = intent.yearTo,
                yearFrom = intent.yearFrom,
                minRating = intent.minRating
            )

        }
        fetchMovies()

    }





    private fun fetchGenres(){
        viewModelScope.launch {
            try{
                val genres = movieRepository.fetchAllGenres()
                setState { copy(genres = genres) }
            }catch (e: Exception){
                setState { copy( error = e) }
            }
        }
    }

    private fun fetchMovies(){

        fetchedMovies?.cancel()

        fetchedMovies = viewModelScope.launch {
            val current = _state.value
            
            setState  {
                copy(
                    isLoading = true,
                    error = null,

                )
            }


                val (sortBy, sortOrder) = when (current.sort) {
                    "Rating" -> "imdb_rating" to "desc"
                    "Popularity" -> "imdb_votes" to "desc"
                    "Year" -> "year" to "desc"
                    "Title" -> "title" to "asc"
                    else -> "imdb_rating" to "desc"
                }

               movieRepository.fetchAllMovies(
                    query = current.query,
                    page = 1,
                    sortBy = sortBy,
                    sortOrder = sortOrder,
                    genreId = current.selectedGenreId,
                    minRating = current.minRating,
                    yearFrom = current.yearFrom,
                    yearTo = current.yearTo
                )  .conflate()
                   .collect {
                    listOfMovies ->
                        setState  {
                            copy(
                                movies= listOfMovies,
                                totalResults = listOfMovies.size ,
                                isLoading = false,
                                error = null,
                                )
                    }

                }



        }
    }


}