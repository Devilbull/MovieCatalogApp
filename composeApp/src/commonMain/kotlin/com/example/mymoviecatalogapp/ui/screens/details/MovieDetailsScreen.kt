package com.example.mymoviecatalogapp.ui.screens.details

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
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
    val urlHandler = LocalUriHandler.current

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
                    .verticalScroll(state = scrollState)
                    .background(Color.White),
            ) {
                if (state.isLoading) {
                    Box(Modifier.fillMaxWidth().padding(50.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else if (state.error != null) {
                    Text(text = "Greška: ${state.error.message}", modifier = Modifier.padding(16.dp))
                } else if (state.data != null) {

                    val movie = state.data
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp)
                            ,
                        contentAlignment = Alignment.Center

                    ){
                        AsyncImage(
                            model = "https://image.tmdb.org/t/p/w500${movie.backdropPath}",
                            contentDescription = null,
                            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.3f))
                        )


                        state.trailer?.let { trailer ->
                            IconButton(
                                onClick = {
                                    onIntent(MovieDetailsContract.Intent.OpenTrailer(trailer.key))


                                    urlHandler.openUri("https://www.youtube.com/watch?v=${trailer.key}")
                                },
                                modifier = Modifier.size(80.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayCircleFilled,
                                    contentDescription = "Play Trailer",
                                    modifier = Modifier.fillMaxSize(),
                                    tint = Color.White
                                )
                            }
                        }
                    }



                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {

                            AsyncImage(
                                model = "https://image.tmdb.org/t/p/w185${movie.posterPath}",
                                contentDescription = movie.title,
                                modifier = Modifier
                                    .size(width = 80.dp, height = 120.dp)
                                    .background(Color.LightGray)
                            )

                            Spacer(modifier = Modifier.width(16.dp))

                            Column {
                                Text(text = movie.title, style = MaterialTheme.typography.headlineMedium)
                                Text(text = "Rating: ${movie.imdbRating}", style = MaterialTheme.typography.bodySmall)
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = movie.tagline,
                            style = MaterialTheme.typography.bodyMedium,
                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                        )

                        Text(text = "Runtime: ${movie.runtime} min", modifier = Modifier.padding(top = 8.dp))

                        Text(
                            text = "Overview:",
                            modifier = Modifier.padding(top = 16.dp),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(text = movie.overview)
                    }
                }
            }
        },
    )
}