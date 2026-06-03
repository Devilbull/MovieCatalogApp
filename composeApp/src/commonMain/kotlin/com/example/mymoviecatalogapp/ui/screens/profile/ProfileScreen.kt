package com.example.mymoviecatalogapp.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Delete
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.mymoviecatalogapp.data.model.MovieItem
import com.example.mymoviecatalogapp.data.model.quiz.QuizScore
import com.example.mymoviecatalogapp.ui.common.appbar.AppBarIcon
import kotlinx.datetime.number


@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onBackClick: () -> Unit,
    onMovieClick: (String) -> Unit,



){
    val state by viewModel.state.collectAsState()



    ProfileScreen(
        state = state,
        onIntent = {
            intent -> viewModel.setEvent(intent)
        },
        onBackClick = onBackClick,
        onMovieClick = onMovieClick,

    )

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProfileScreen(
    state: ProfileContract.UiState,
    onIntent: (ProfileContract.Intent) -> Unit,
    onBackClick: () -> Unit,
    onMovieClick: (String) -> Unit,

){
    var activeTab by rememberSaveable { mutableStateOf("favorites") }
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(text = "Your profile")
                },
                navigationIcon = {
                    AppBarIcon(
                        icon = Icons.AutoMirrored.Default.ArrowBack,
                        onClick = onBackClick
                    )
                }
            )
        },
        content = { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center
            ){
                if(state.isLoading){
                    CircularProgressIndicator(color = Color(0xFF9C27B0))
                }else if(state.error != null){
                    Text(
                        text = "Error: ${state.error.message}",
                        color = MaterialTheme.colorScheme.error,
                    )
                }else{
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ){
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ){
                            Icon(
                                imageVector = Icons.Default.AccountCircle,
                                contentDescription = "Profile Avatar",
                                tint = Color(0xFF9C27B0),
                                modifier = Modifier.size(100.dp)
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            if(state.user != null){

                                Text(
                                    text = state.user.name,
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    text = "@${state.user.username}",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = Color.Gray
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            if (activeTab == "favorites") {
                                Button(onClick = { activeTab = "favorites" }, modifier = Modifier.weight(1f)) { Text("Favs", fontSize = 12.sp) }
                            } else {
                                OutlinedButton(onClick = { activeTab = "favorites" }, modifier = Modifier.weight(1f)) { Text("Favs", fontSize = 12.sp) }
                            }
                            if (activeTab == "watchLater") {
                                Button(onClick = { activeTab = "watchLater" }, modifier = Modifier.weight(1f)) { Text("Watchlist", fontSize = 12.sp) }
                            } else {
                                OutlinedButton(onClick = { activeTab = "watchLater" }, modifier = Modifier.weight(1f)) { Text("Watchlist", fontSize = 12.sp) }
                            }
                            if (activeTab == "quiz") {
                                Button(onClick = { activeTab = "quiz" }, modifier = Modifier.weight(1f)) { Text("Quiz", fontSize = 12.sp) }
                            } else {
                                OutlinedButton(onClick = { activeTab = "quiz" }, modifier = Modifier.weight(1f)) { Text("Quiz", fontSize = 12.sp) }
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))
                        when(activeTab){

                            "favorites" -> {
                                MovieListSection(
                                title = "Favorites",
                                count = state.favoriteCount,
                                movies = state.favMovies,
                                onMovieClick = onMovieClick,
                                onRemoveClick = { movieId ->
                                    onIntent(ProfileContract.Intent.RemoveFavorite(movieId))
                                },
                                modifier = Modifier.weight(1f)
                                )
                           }
                           "watchLater" -> {
                                MovieListSection(
                                    title = "Watch later",
                                    count = state.watchlistCount,
                                    movies = state.watchLaterMovies,
                                    onMovieClick = onMovieClick,
                                    onRemoveClick = { movieId ->
                                        onIntent(ProfileContract.Intent.RemoveWatchlist(movieId))
                                    },
                                    modifier = Modifier.weight(1f),
                                )
                           }
                           "quiz" ->{
                               QuizHistorySection(
                                   history = state.quizHistory,
                                   highScore = state.highScore,
                                   quizPlayed = state.quizPlayed,
                                   modifier = Modifier.weight(1f),
                               )
                           }

                        }






                        Spacer(modifier = Modifier.height(50.dp))
                        Button(
                            onClick = {
                                onIntent(ProfileContract.Intent.Logout)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9C27B0)),
                            modifier = Modifier.fillMaxWidth(0.8f),
                            shape = RoundedCornerShape(55),
                        ){
                            Text(
                                text = "Log Out",
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }

                }


            }

        }
    )

}

@Composable
private fun MovieListSection(
    title: String,
    count: Int,
    movies: List<MovieItem>,
    onMovieClick: (String) -> Unit,
    onRemoveClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = "$count",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF9C27B0)
        )
        Text(text = title, style = MaterialTheme.typography.bodyMedium)

        Spacer(modifier = Modifier.height(8.dp))

        if (movies.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(text = "No movies here.", color = Color.Gray)
            }
        } else {

            LazyColumn(modifier = Modifier.fillMaxSize()) {
                itemsIndexed(items = movies, key = { _, movie -> movie.imdbId }) { index,movieItem ->
                   val backgroundColor = if (index % 2 == 0){
                        Color.Transparent
                    }else{
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)
                    }

                        MovieListItem(
                            movieItem = movieItem,
                            backgroundColor = backgroundColor,
                            onClick = { onMovieClick(movieItem.imdbId) },
                            onRemoveClick = { onRemoveClick(movieItem.imdbId) }
                        )



                }
            }
        }
    }
}

@Composable
private fun QuizHistorySection(
    history: List<QuizScore>,
    modifier: Modifier = Modifier,
    quizPlayed: Int,
    highScore: Double,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .background(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = highScore.toString(),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(text = "High Score", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .background(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = quizPlayed.toString(),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(text = "Played", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                }
            }
        }

        Text(text = "Quiz history", style = MaterialTheme.typography.bodyMedium)
        Spacer(modifier = Modifier.height(8.dp))

        if (history.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(text = "0 quiz games played.", color = Color.Gray)
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                itemsIndexed(items = history, key = { _, score -> score.id }) { index,scoreItem ->
                    val backgroundColor = if (index % 2 == 0){
                        Color.Transparent
                    }else{
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)
                    }
                    ListItem(
                        colors = ListItemDefaults.colors(
                            containerColor = backgroundColor,
                        ),
                        headlineContent = {
                            Text(
                                text = "Score: ${scoreItem.score}",
                                fontWeight = FontWeight.Bold
                            )
                        }
                        ,
                        supportingContent = {
                            val instant = kotlin.time.Instant.fromEpochMilliseconds(scoreItem.timestamp)

                            val localDateTime = instant.toLocalDateTime(TimeZone.currentSystemDefault())

                            val dd = localDateTime.day.toString().padStart(2, '0')
                            val mm = localDateTime.month.number.toString().padStart(2, '0')
                            val yy = localDateTime.year
                            val h = localDateTime.hour.toString().padStart(2, '0')
                            val min = localDateTime.minute.toString().padStart(2, '0')

                            Text(text = "$dd.$mm.$yy. at $h:$min", color = Color.Gray)
                        },
                        leadingContent = {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = Color(0xFFFFC107)
                            )
                        }
                    )


                }
            }
        }
    }
}


@Composable
private fun MovieListItem(
    movieItem: MovieItem,
    onClick: () -> Unit,
    onRemoveClick: () -> Unit,
    backgroundColor: Color
) {
    ListItem(
        modifier = Modifier.clickable(onClick = onClick),
        colors = ListItemDefaults.colors(
            containerColor = backgroundColor,
        ),
        headlineContent = {
            Text(
                text = movieItem.title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        supportingContent = {
            Column {

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        modifier = Modifier.size(24.dp),
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = Color.Red,
                    )
                    Text(text = "${movieItem.imdbRating} / 10 ")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "${movieItem.year} year")
                    Spacer(modifier = Modifier.width(8.dp))
                }
            }
        },
        leadingContent = {
            AsyncImage(
                modifier = Modifier.size(72.dp),
                model = "https://image.tmdb.org/t/p/w342${movieItem.posterPath}",
                contentDescription = movieItem.title,
                contentScale = ContentScale.Crop,
                placeholder = rememberVectorPainter(Icons.Default.Photo),
            )
        },
        trailingContent = {
            IconButton(onClick = onRemoveClick) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Remove movie",
                    tint = Color.Gray
                )
            }
        }
    )
}