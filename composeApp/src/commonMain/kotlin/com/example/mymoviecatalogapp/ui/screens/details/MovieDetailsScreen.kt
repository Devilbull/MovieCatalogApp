package com.example.mymoviecatalogapp.ui.screens.details

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.mymoviecatalogapp.ui.common.appbar.AppBarIcon


@Composable
fun  MovieDetailsScreen(
    viewModel: MovieDetailsViewModel,
    onClose: () -> Unit,
){
    val state by viewModel.state.collectAsState()
    MovieDetailsScreen(
        state = state,
        onIntent = {
            intent -> viewModel.onIntent(intent)
        },
        onClose = onClose,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MovieDetailsScreen(
    state: MovieDetailsContract.UiState,
    onIntent: (MovieDetailsContract.Intent) -> Unit,
    onClose: () -> Unit,
){
    val scrollState = rememberScrollState()
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(text = "Movie Details")
                },
                navigationIcon = {
                    AppBarIcon(
                        icon = Icons.AutoMirrored.Default.ArrowBack,
                        onClick = onClose,
                    )

                },

            )
        },
        content = { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(state = scrollState),
            ) {
                if (state.isLoading) {
                    Box(Modifier.fillMaxWidth().padding(50.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else if (state.error != null) {
                    Text(text = "Greška: ${state.error.message}", modifier = Modifier.padding(16.dp))
                } else if (state.data != null) {

                    val movie = state.data


                    AsyncImage(
                        model = "https://image.tmdb.org/t/p/w500${movie.backdropPath}",
                        contentDescription = null,
                        modifier = Modifier.fillMaxWidth().height(250.dp)
                    )

                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = movie.title, style = MaterialTheme.typography.headlineMedium)
                        Text(text = movie.tagline, style = MaterialTheme.typography.bodyMedium)
                        Text(text = "Rating: ${movie.imdbRating}", modifier = Modifier.padding(top = 8.dp))
                        Text(text = "Runtime: ${movie.runtime} min")
                        Text(text = "Overview:", modifier = Modifier.padding(top = 16.dp), style = MaterialTheme.typography.titleMedium)
                        Text(text = movie.overview)
                    }
                }
            }
        },
    )
}