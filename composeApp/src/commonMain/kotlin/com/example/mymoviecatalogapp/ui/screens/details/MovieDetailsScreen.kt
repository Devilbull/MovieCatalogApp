package com.example.mymoviecatalogapp.ui.screens.details

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.mymoviecatalogapp.ui.common.appbar.AppBarIcon
import kotlin.math.roundToInt

@Composable
fun MovieDetailsScreen(
    viewModel: MovieDetailsViewModel,
    onClose: () -> Unit,
){
    val state by viewModel.state.collectAsState()
    MovieDetailsScreen(
        state = state,
        onIntent = { intent -> viewModel.setEvent(intent) },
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
                title = { Text(text = "Movie Details") },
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
                    ErrorScreen(
                        errorMsg = state.error.message ?: "Unknown error",
                        onRetry = { onIntent(MovieDetailsContract.Intent.Retry) }
                    )
                } else if (state.data != null) {
                    val movie = state.data

                    Box(modifier = Modifier.fillMaxWidth().height(350.dp)){
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(250.dp),
                            contentAlignment = Alignment.Center
                        ){
                            if (movie.backdropPath.isNotEmpty()) {
                                AsyncImage(
                                    model = "https://image.tmdb.org/t/p/w500${movie.backdropPath}",
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Box(modifier = Modifier.fillMaxSize().background(Color.DarkGray))
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                                            colors = listOf(
                                                Color.Transparent,
                                                Color.Black.copy(alpha = 0.5f),
                                                Color.White
                                            ),
                                            startY = 300f
                                        )
                                    )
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
                        Spacer(modifier = Modifier.width(16.dp))
                        Row(modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .padding(top = 200.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = "https://image.tmdb.org/t/p/w342${movie.posterPath}",
                                contentDescription = movie.title,
                                modifier = Modifier
                                    .size(width = 110.dp, height = 160.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.LightGray),
                                contentScale = ContentScale.Crop
                            )

                            Spacer(modifier = Modifier.width(16.dp))

                            Column {
                                Text(text = movie.title, style = MaterialTheme.typography.headlineMedium)
                                val runtimeText = if (movie.runtime > 0) "${movie.runtime} min" else "Runtime N/A"
                                Text(text = "${movie.year} : $runtimeText", modifier = Modifier.padding(top = 8.dp))
                            }
                        }
                    }

                    Column(modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally){
                        Button(
                            onClick = { onIntent(MovieDetailsContract.Intent.Favorite) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9C27B0)),
                            modifier = Modifier.fillMaxWidth(0.8f),
                            shape = RoundedCornerShape(55),
                        ){
                            Text(
                                text = if(state.isFavorite) "Remove favorite" else "Add favorite",
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Button(
                            onClick = { onIntent(MovieDetailsContract.Intent.WatchLater) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9C27B0)),
                            modifier = Modifier.fillMaxWidth(0.8f),
                            shape = RoundedCornerShape(55),
                        ){
                            Text(
                                text = if(state.isForWatchLater) "Remove from watch later" else "Watch later",
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }

                    Column(modifier = Modifier.padding(16.dp)) {
                        Row (
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ){
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = Color(0xFFFFC107),
                                    modifier = Modifier.size(24.dp)
                                )
                                Text(
                                    text = "${movie.imdbRating} / 10",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = "${formatLargeNumber(movie.imdbVotes)} votes", style = MaterialTheme.typography.labelSmall)
                            }

                            val num = ((movie.tmdbRating)*10).roundToInt() / 10.0
                            if (num > 0) {
                                Text(
                                    text = "TMDB $num",
                                    color = Color(0xFF01B4E4),
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.padding(bottom = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ){
                            movie.genres.forEach { genre ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(Color(0xFF9C27B0))
                                        .padding(horizontal = 16.dp, vertical = 6.dp)
                                ) {
                                    Text(text = genre.name, color = Color.White, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }

                        if (movie.tagline.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = movie.tagline,
                                style = MaterialTheme.typography.bodyMedium,
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                            )
                        }

                        Text(
                            text = "Overview:",
                            modifier = Modifier.padding(top = 16.dp),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(text = movie.overview)
                    }

                    if (movie.budget > 0 || movie.revenue > 0) {
                        Text(
                            text = "Info",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ){
                            InfoBadge(label = "Budget", value = formatLargeNumber(movie.budget))
                            InfoBadge(label = "Revenue", value = formatLargeNumber(movie.revenue))
                            InfoBadge(label = "Language", value = movie.languageCode.uppercase())
                            val num = ((movie.popularity)*10).roundToInt() / 10.0
                            InfoBadge(label = "Popularity", value = "$num")
                        }
                    }

                    val movieImages = state.movieImages?.backdrops ?: emptyList()
                    if (movieImages.isNotEmpty()) {
                        Text(
                            text = "Images",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp)
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ){
                            items(movieImages.take(3)) { image ->
                                AsyncImage(
                                    model = "https://image.tmdb.org/t/p/w500${image.filePath}",
                                    contentDescription = null,
                                    modifier = Modifier
                                        .width(280.dp)
                                        .height(160.dp)
                                        .clip(RoundedCornerShape(12.dp)),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }
                    }

                    val castList = state.cast?.take(12) ?: emptyList()
                    if (castList.isNotEmpty()) {
                        Text(text = "Cast",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(start = 16.dp, top = 24.dp, bottom = 8.dp)
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            castList.forEach { person ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                ) {
                                    if (!person.profilePath.isNullOrEmpty()) {
                                        AsyncImage(
                                            model = "https://image.tmdb.org/t/p/w185${person.profilePath}",
                                            contentDescription = person.name,
                                            modifier = Modifier.size(80.dp).clip(CircleShape),
                                            contentScale = ContentScale.Crop
                                        )
                                    } else {
                                        Box(modifier = Modifier.size(80.dp).clip(CircleShape).background(Color.LightGray))
                                    }
                                    Text(text = person.name, modifier = Modifier.padding(5.dp) ,style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }
        },
    )
}

@Composable
fun ErrorScreen(
    errorMsg: String,
    onRetry: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = Color.Red,
                modifier = Modifier.size(48.dp)
            )

            Text(
                text = "Something went wrong",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = errorMsg,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick =  onRetry,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9C27B0)),
                shape = RoundedCornerShape(50)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(text = "Try Again")
                }
            }
        }
    }
}

@Composable
fun InfoBadge(label: String?, value: String) {
    Column(
        modifier = Modifier
            .background(Color(0xFFF5F5F5), RoundedCornerShape(8.dp))
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (label != null) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
        }
        Text(text = value, style = MaterialTheme.typography.bodyMedium)
    }
}

fun formatLargeNumber(amount: Int): String {
    return when {
        amount >= 1_000_000_000 -> {
            val value = amount / 1_000_000_000.0
            if (value >= 10.0) "${value.toInt()}B" else "${(value * 10).roundToInt() / 10.0}B"
        }
        amount >= 1_000_000 -> {
            val value = amount / 1_000_000.0
            if (value >= 10.0) "${value.toInt()}M" else "${(value * 10).roundToInt() / 10.0}M"
        }
        amount >= 1_000 -> {
            val value = amount / 1_000.0
            if (value >= 10.0) "${value.toInt()}K" else "${(value * 10).roundToInt() / 10.0}K"
        }
        else -> amount.toString()
    }
}