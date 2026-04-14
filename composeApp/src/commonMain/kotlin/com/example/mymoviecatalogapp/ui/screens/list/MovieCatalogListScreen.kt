package com.example.mymoviecatalogapp.ui.screens.list

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.example.mymoviecatalogapp.App
import com.example.mymoviecatalogapp.data.model.MovieItem
import com.example.mymoviecatalogapp.ui.common.appbar.AppBarIcon
import com.example.mymoviecatalogapp.ui.screens.details.formatLargeNumber

@Composable
fun MovieCatalogListScreen(
    viewModel: MovieCatalogListViewModel,
    onMovieClick: (movieId: String) -> Unit,
){
    val state by viewModel.state.collectAsState()

    MovieCatalogListScreen(
        state = state,
        onIntent = {
            intent -> viewModel.onIntent(intent)
        },
        onMovieClick = onMovieClick,

        )


}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MovieCatalogListScreen(
    state: MovieCatalogListContract.UiState,
    onIntent: (MovieCatalogListContract.Intent) -> Unit,
    onMovieClick: ((movieId : String) -> Unit)? = null,
){
    var isFilterMode by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(text = if (isFilterMode) "Filter Movies" else "Movies Catalog")
                },
                navigationIcon = {
                    if(isFilterMode){
                        AppBarIcon(
                            icon = Icons.Default.ArrowBack,
                            onClick = { isFilterMode = false}
                        )
                    }
                },
                actions = {
                    if(!isFilterMode){
                        Button(
                            onClick = { isFilterMode = true   },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF9C27B0),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(50)
                        ){
                            Text(text = "Filter")
                        }
                    }else{

                            Text(text = "Clear All")

                    }
                }
            )
        },
        content = { paddingValues ->
            if(isFilterMode){
                FilterOptionContent(paddingValues,onIntent)
            }else{
                MovieCatalogContent(
                    paddingValues,
                    state,
                    scrollState,
                    onMovieClick,
                    onIntent
                )
            }



        },
    )
}

@Composable
fun FilterOptionContent(
    paddingValues: PaddingValues,
    onIntent: (MovieCatalogListContract.Intent) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(16.dp)
    ) {
        Text("Stay tuned")

    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MovieCatalogContent(
    paddingValues: PaddingValues,
    state: MovieCatalogListContract.UiState,
    scrollState: ScrollState,
    onMovieClick: ((movieId : String) -> Unit)? = null,
    onIntent: (MovieCatalogListContract.Intent) -> Unit,
){
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
    ){
        SortSection(
            selectedSort = state.sort,
            onSortSelected = { newSort ->
                onIntent(MovieCatalogListContract.Intent.SortChanged(newSort))
            }
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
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
                state.movies.forEachIndexed { index, movieItem ->
                    val backgroundColor = if (index % 2 == 0){
                        Color.Transparent
                    }else{
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)
                    }
                    Surface(
                        color = backgroundColor,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        MoviesListItem(
                            movieItem = movieItem,
                            onClick = {
                                onMovieClick?.invoke(movieItem.imdbId)
                            },
                        )
                    }

                }
            }


        }
    }

}



@Composable
private fun MoviesListItem(
    movieItem: MovieItem,
    onClick:( () -> Unit)? = null,
) {
    ListItem(
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .clickable(
            enabled = onClick != null,
            onClick = { onClick?.invoke() },
        ),
        leadingContent = {
            AsyncImage(
                model = "https://image.tmdb.org/t/p/w185${movieItem.posterPath}",
                contentDescription = movieItem.title,
                modifier = Modifier
                    .size(width = 100.dp, height = 150.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )
        },
        headlineContent = {
            Text(
                text = movieItem.title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        supportingContent = {
            Column(
                modifier = Modifier.padding(top = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "${movieItem.year}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ){
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = Color(0xFFFFC107),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${movieItem.imdbRating}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${formatLargeNumber(movieItem.imdbVotes)} votes",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )

                }
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    movieItem.genres.forEach { genre ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color(0xFF9C27B0).copy(alpha = 0.9f))
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = genre.name,
                                color = Color.White,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                }


            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SortSection(
    selectedSort: String,
    onSortSelected: (String) -> Unit
){
    var expanded by remember { mutableStateOf(false) }
    val options = listOf("Rating", "Year", "Title", "Popularity")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.Start
    ){
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = {expanded = it}
        ){
            Surface(
                modifier = Modifier
                    .menuAnchor()
                    .clip(RoundedCornerShape(24.dp)),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Sort by: $selectedSort",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Icon(
                        imageVector = if(expanded) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown,
                        contentDescription = null
                    )
                }
            }
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = {expanded = false}
            ){
                options.forEach { option ->
                    DropdownMenuItem(
                        text = {Text(option)},
                        onClick = {
                            onSortSelected(option)
                            expanded = false
                        }
                    )
                }
            }
        }
    }


}

