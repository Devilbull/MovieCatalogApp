package com.example.mymoviecatalogapp.data.repository

import com.example.mymoviecatalogapp.data.api.MovieApi
import com.example.mymoviecatalogapp.data.db.MovieDao
import com.example.mymoviecatalogapp.data.db.MovieData
import com.example.mymoviecatalogapp.data.db.toMovieItem
import com.example.mymoviecatalogapp.data.model.Genre
import com.example.mymoviecatalogapp.data.model.MovieCast
import com.example.mymoviecatalogapp.data.model.MovieDetails
import com.example.mymoviecatalogapp.data.model.MovieImagesResponse
import com.example.mymoviecatalogapp.data.model.MovieItem
import com.example.mymoviecatalogapp.data.model.MovieTrailerItem
import io.github.aakira.napier.Napier
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map


class MovieRepositoryImpl(
    private val movieApi: MovieApi,
    private val movieDao: MovieDao
) : MovieRepository {

    override suspend fun fetchAllMovies(
        query: String?,
        page: Int,
        sortBy: String?,
        sortOrder: String?,
        genreId: Int? ,
        minRating: Float?,
        yearFrom: Int?,
        yearTo: Int?
    ): Flow<List<MovieItem>>{
        //Napier.d(tag = "MOJA_APLIKACIJA") {"Šaljem API-ju sort ključ: $sortBy"}
       /*
        val moviesDB = movieDao.getAllMovies().map {
            movieDB ->
            MovieItem(
                genres = movieDB.genres,
                imdbId = movieDB.imdbId,
                imdbRating = movieDB.imdbRating,
                imdbVotes = movieDB.imdbVotes,
                posterPath = movieDB.posterPath,
                title = movieDB.title,
                year = movieDB.year
            )
        }
        emit(value = moviesDB)*/
        /*try{

            val localMoviesSize = movieDao.getAllMovies().size

           if(localMoviesSize == 0){
               val response = movieApi.getAllMovies(
                   query = query,
                   page = page,
                   pageSize = 20,
                   sortBy = sortBy,
                   sortOrder = sortOrder,
                   genreId = genreId,
                   minRating = minRating,
                   yearFrom = yearFrom,
                   yearTo = yearTo
               )

               val moviesFromAPI = response.items

               val moviesToDB = moviesFromAPI.map {
                       movie ->
                   MovieData(
                       imdbId = movie.imdbId,
                       title = movie.title,
                       year = movie.year,
                       posterPath = movie.posterPath,
                       imdbRating = movie.imdbRating,
                       imdbVotes = movie.imdbVotes,
                       genres = movie.genres
                   )
               }


               movieDao.insertAll(moviesToDB)
           }



        }catch (e: Exception){

            e.printStackTrace()
        }*/

        return movieDao.getMoviesFiltered(
            query = query,
            genreId = genreId,
            yearFrom = yearFrom ?: 1920,
            yearTo = yearTo ?: 2026,
            minRating = minRating,
            sortBy = sortBy ?: "imdb_rating",
            sortOrder = sortOrder ?: "desc"
        ).map { cachedMovies ->
            cachedMovies.map { it.toMovieItem() }
        }.flowOn(Dispatchers.IO)
    }

    override suspend fun backgroundFetchingRestOfMovies(){
        try{

            val currentLocalCount = movieDao.getAllMovies().size
            if (currentLocalCount > 350) {
                Napier.d(tag = "MOJA_APLIKACIJA") {"Velicina: $currentLocalCount"}
                return
            }


            var currPage = 1
            var hasMore = true
            val maxPageSize = 100

            if (currentLocalCount > 0) {
                currPage = (currentLocalCount / maxPageSize) + 1
            }


            while(hasMore) {
                val response = movieApi.getAllMovies(
                    page = currPage,
                )

                val moviesFromAPI = response.items
                if (moviesFromAPI.isNotEmpty()) {
                    val moviesToDB = moviesFromAPI.map { movie ->
                        MovieData(
                            imdbId = movie.imdbId,
                            title = movie.title,
                            year = movie.year,
                            posterPath = movie.posterPath,
                            imdbRating = movie.imdbRating,
                            imdbVotes = movie.imdbVotes,
                            genres = movie.genres
                        )
                    }


                    movieDao.insertAll(moviesToDB)

                    kotlinx.coroutines.delay(300)

                    if (moviesFromAPI.size < maxPageSize) {
                        hasMore = false
                    } else {
                        currPage++
                    }


                } else {
                    hasMore = false
                }
            }


        }catch (e: Exception){
            e.printStackTrace()
        }
    }


    override suspend fun fetchMovieById(id: String): MovieDetails? {

            val movieDetails  = movieApi.getMovieById(id)
            return movieDetails

    }

    override suspend fun fetchMovieTrailerById(
        id: String,
        type: String?
    ): List<MovieTrailerItem> {
        return movieApi.getMovieTrailer(id,type)
    }

    override suspend fun fetchMovieCastById(
        id: String,
        page: Int
    ): List<MovieCast> {
        return movieApi.getMovieCast(id = id,page=page).items
    }

    override suspend fun fetchMovieImagesById(
        id: String,
        type: String?
    ): MovieImagesResponse {
        return movieApi.getMovieImages(id = id)
    }

    override suspend fun fetchAllGenres(query: String?): List<Genre> {
        return movieApi.getGenres(query = query)
    }

    override fun getFavoriteMovies(): Flow<List<MovieItem>> {
        return movieDao.getFavoriteMovies().map {
            list ->
                list.map { it.toMovieItem() }
        }
    }

    override fun getWatchLaterMovies(): Flow<List<MovieItem>> {
        return movieDao.getWatchLaterMovies().map {
            list ->
                list.map { it.toMovieItem() }
        }
    }

    override suspend fun toggleFavorite(movieId: String, isFavoriteNow: Boolean) {
        movieDao.updateFavorite(movieId,isFavoriteNow)

        try{
            if(isFavoriteNow){
                movieApi.addMovieToFavorites(movieId)
            }else{
                movieApi.removeMovieFromFavorites(movieId)
            }

        }catch (e: Exception){
            movieDao.updateFavorite(movieId, !isFavoriteNow)
            throw e
        }
    }

    override suspend fun toggleWatchlist(movieId: String, isWatchlistNow: Boolean) {
        movieDao.updateWatchLaterList(movieId,isWatchlistNow)

        try{
            if(isWatchlistNow){
                movieApi.addMovieToWatchLaterList(movieId)
            }else{
                movieApi.removeMovieFromWatchLaterList(movieId)
            }

        }catch (e: Exception){
            movieDao.updateWatchLaterList(movieId, !isWatchlistNow)
            throw e
        }
    }

    override suspend fun syncFavAndWatchLaterLists() {
        try{
            val fetchedFavorites = movieApi.getFavoriteMovies()
            val favMovies = fetchedFavorites.map {
                movie ->
                MovieData(
                    imdbId = movie.imdbId,
                    title = movie.title,
                    year = movie.year,
                    posterPath = movie.posterPath,
                    imdbRating = movie.imdbRating,
                    imdbVotes = movie.imdbVotes,
                    genres = movie.genres,
                    isFavorite = true,
                )
            }

            movieDao.insertAll(favMovies)

            val fetchedWatchLater = movieApi.getWatchLaterMovies()
            val watchLaterMovies = fetchedWatchLater.map {
                    movie ->
                MovieData(
                    imdbId = movie.imdbId,
                    title = movie.title,
                    year = movie.year,
                    posterPath = movie.posterPath,
                    imdbRating = movie.imdbRating,
                    imdbVotes = movie.imdbVotes,
                    genres = movie.genres,
                    isWatchlist = true,
                )
            }

            movieDao.insertAll(watchLaterMovies)



        }catch (e: Exception){
            e.printStackTrace()
        }
    }

    override suspend fun clearFavaAndWatchLater() {
        movieDao.clearFavAndWatchLater()
    }

    override suspend fun getLocalMovieDetails(id: String): MovieDetails? {
        val cachedMovie = movieDao.getAllMovies().find {
            it.imdbId == id
        }
        return cachedMovie?.let {
            MovieDetails(
                imdbId = it.imdbId,
                title = it.title,
                year = it.year,
                posterPath = it.posterPath,
                imdbRating = it.imdbRating,
                imdbVotes = it.imdbVotes,
                genres = it.genres,
                backdropPath = "",
                overview = "Overview is not available offline.",
                runtime = 0,
                releaseDate = "",
                budget = 0,
                homepage = "",
                languageCode = "en",
                originalTitle = it.title,
                popularity = 0.0,
                revenue = 0,
                tagline = "Offline Mode",
                tmdbId = 0,
                tmdbRating = 0.0,
                tmdbVotes = 0
            )
        }

    }

    override suspend fun getMoviesOfflineFiltered(
        query: String?,
        genreId: Int?,
        yearFrom: Int?,
        yearTo: Int?,
        minRating: Float?,
        sortBy: String,
        sortOrder: String
    ): Flow<List<MovieData>> {
      return  movieDao.getMoviesFiltered(
            query = query,
            genreId = genreId,
            yearFrom = yearFrom,
            yearTo = yearTo,
            minRating = minRating,
            sortBy = sortBy,
            sortOrder = sortOrder,
        )
    }

    override suspend fun getAllQuizMovies(): List<MovieItem> {
        return movieDao.getAllMovies().map {
            it.toMovieItem()
        }
    }
}