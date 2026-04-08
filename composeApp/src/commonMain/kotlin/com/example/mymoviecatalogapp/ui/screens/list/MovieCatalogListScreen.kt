package com.example.mymoviecatalogapp.ui.screens.list

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.mymoviecatalogapp.data.model.MovieItem
import com.example.mymoviecatalogapp.ui.common.appbar.AppBarIcon

@Composable
fun MovieCatalogListScreen(
    viewModel: MovieCatalogListViewModel,
    onMovieClick: (movieId: String) -> Unit,
){
    val state by viewModel.state.collectAsState()

    MovieCatalogListScreen(
        state = state,
        onMovieClick = onMovieClick,

        )


}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MovieCatalogListScreen(
    state: MovieCatalogListContract.UiState,
    onMovieClick: ((movieId : String) -> Unit)? = null,
){
    val scrollState = rememberScrollState()
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(text = "Movies Catalog")
                },
                actions = {
                    AppBarIcon(
                        icon = Icons.Default.Refresh,
                        onClick = {

                        },
                    )
                }
            )
        },
        content = { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(state = scrollState)
            ) {
                if(state.isLoading){
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ){
                        CircularProgressIndicator()
                    }


                }else if(state.error != null){
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ){
                        Text(text = "Error: ${state.error.message}")
                    }

                }else if(state.movies.isEmpty()){
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ){
                        Text(text = "No movies yet.")
                    }
                }else{
                    state.movies.forEach { movieItem ->
                        MoviesListItem(
                            movieItem = movieItem,
                            onClick = {
                                onMovieClick?.invoke(movieItem.imdbId)
                            },
                        )
                    }
                }


            }
        },
    )
}


@Composable
private fun MoviesListItem(
    movieItem: MovieItem,
    onClick:( () -> Unit)? = null,
) {
    ListItem(
        modifier = Modifier.clickable(
            enabled = onClick != null,
            onClick = { onClick?.invoke() },
        ),
        leadingContent = {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .background(Color.LightGray)
            )
        },
        headlineContent = {
            Text(text = movieItem.title)
        },
        supportingContent = {
            Column {
                Text(text = "Year: ${movieItem.year}")
                Text(text = "Rating: ${movieItem.imdbRating}")
                Text(text = "Genres: ${movieItem.genres.joinToString { it.name }}")
            }
        },
        trailingContent = {
            Text(text = "${movieItem.imdbVotes} v")
        }
    )
}