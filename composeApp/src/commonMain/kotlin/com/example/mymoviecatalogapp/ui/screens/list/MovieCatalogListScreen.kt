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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderColors
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.mymoviecatalogapp.data.model.MovieItem
import com.example.mymoviecatalogapp.ui.common.appbar.AppBarIcon
import com.example.mymoviecatalogapp.ui.screens.details.formatLargeNumber
import kotlinx.datetime.LocalDate
import kotlin.math.roundToInt
import androidx.compose.foundation.lazy.itemsIndexed

@Composable
fun MovieCatalogListScreen(
    viewModel: MovieCatalogListViewModel,
    onMovieClick: (movieId: String) -> Unit,
    onProfileClick: () -> Unit,
    onQuizClick: () -> Unit,
){
    val state by viewModel.state.collectAsState()

    MovieCatalogListScreen(
        state = state,
        onIntent = {
            intent -> viewModel.setEvent(intent)
        },
        onMovieClick = onMovieClick,
        onProfileClick = onProfileClick,
        onQuizClick = onQuizClick,
        )



}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MovieCatalogListScreen(
    state: MovieCatalogListContract.UiState,
    onIntent: (MovieCatalogListContract.Intent) -> Unit,
    onMovieClick: ((movieId : String) -> Unit)? = null,
    onProfileClick: () -> Unit,
    onQuizClick: () -> Unit,
){
    var isFilterMode by rememberSaveable { mutableStateOf(false) }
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
                        Row(verticalAlignment = Alignment.CenterVertically) {

                            Button(
                                onClick = onQuizClick,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF4CAF50),
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.padding(end = 4.dp)
                            ) {
                                Text("Quiz")
                            }

                            AppBarIcon(
                                icon = Icons.Default.Person,
                                onClick = onProfileClick
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = { isFilterMode = true },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF9C27B0),
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(50)
                            ){
                                Text(text = "Filter")
                            }
                        }
                    }else{
                        Button(
                            onClick = {
                                onIntent(MovieCatalogListContract.Intent.ClearFilters)

                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF9C27B0),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(50)
                        ){
                            Text(text = "Clear All")
                        }



                    }
                }
            )
        },
        content = { paddingValues ->
            if(isFilterMode){
                FilterOptionContent(
                    paddingValues,
                    state,
                    onIntent,
                    onFiltersApplied = { isFilterMode = false }
                )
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterOptionContent(
    paddingValues: PaddingValues,
    state: MovieCatalogListContract.UiState,
    onIntent: (MovieCatalogListContract.Intent) -> Unit,
    onFiltersApplied: () -> Unit
) {
    var sliderPosition by rememberSaveable(state.resetFiltersTrigger) {
        mutableFloatStateOf(state.minRating ?: 0f)
    }

    var yearFrom by rememberSaveable(state.resetFiltersTrigger) {
        mutableStateOf(state.yearFrom?.toString() ?: "1920")
    }

    var yearTo by rememberSaveable(state.resetFiltersTrigger) {
        mutableStateOf(state.yearTo?.toString() ?: "2026")
    }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(text = "Search",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(start = 16.dp, top = 24.dp, bottom = 8.dp)
        )
        OutlinedTextField(
            value = state.query ?: "",
            onValueChange = { newQuery ->
                onIntent(MovieCatalogListContract.Intent.SearchChanged(newQuery))
            },
            label = {
                Text("Search by movie title...")
                    },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(12.dp),
            singleLine = true
        )
        Text(text = "Genre",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(start = 16.dp, top = 24.dp, bottom = 8.dp)
        )

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ){
            state.genres?.forEach { genre ->
                val isSelected = state.selectedGenreId == genre.id
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (isSelected) Color(0xFF9C27B0) else Color.LightGray.copy(alpha = 0.2f)
                        )
                        .clickable {
                            onIntent(MovieCatalogListContract.Intent.GenreSelected(genre.id))
                        }
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = genre.name,
                        color = if (isSelected) Color.White else Color.Black,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Text(text = "Year range",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(start = 16.dp, top = 24.dp, bottom = 8.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = yearFrom,
                onValueChange = { if (it.all { char -> char.isDigit() }) yearFrom = it },
                label = { Text("From") },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                leadingIcon = {
                    IconButton(onClick = { yearFrom = updateYear(yearFrom, -1) }) {
                        Icon(Icons.Default.Remove, contentDescription = "Decrease")
                    }
                },
                trailingIcon = {
                    IconButton(onClick = { yearFrom = updateYear(yearFrom, 1) }) {
                        Icon(Icons.Default.Add, contentDescription = "Increase")
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )
            OutlinedTextField(
                value = yearTo,
                onValueChange = { if (it.all { char -> char.isDigit() }) yearTo = it },
                label = { Text("To") },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                leadingIcon = {
                    IconButton(onClick = { yearTo = updateYear(yearTo, -1) }) {
                        Icon(Icons.Default.Remove, contentDescription = "Decrease")
                    }
                },
                trailingIcon = {
                    IconButton(onClick = { yearTo = updateYear(yearTo, 1) }) {
                        Icon(Icons.Default.Add, contentDescription = "Increase")
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )
        }



        Text(text = "Minimum rating",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(start = 16.dp, top = 24.dp, bottom = 8.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, top = 24.dp, end = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ){

            Text(
                text = sliderPosition.toString(),
                style = MaterialTheme.typography.headlineSmall,
                color = Color(0xFF9C27B0),
                fontWeight = FontWeight.Bold
            )
            Slider(
                value = sliderPosition,
                onValueChange = { sliderPosition = ((it*10).roundToInt() / 10.0).toFloat() },
                valueRange = 0f..10f,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                colors = SliderDefaults.colors(
                    thumbColor = Color(0xFF9C27B0),
                    activeTrackColor = Color(0xFF9C27B0),
                    inactiveTrackColor = Color(0xFF9C27B0).copy(alpha = 0.24f),
                    activeTickColor = Color.White.copy(alpha = 0.5f),
                    inactiveTickColor = Color(0xFF9C27B0).copy(alpha = 0.5f)
                )
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                onIntent(MovieCatalogListContract.Intent.ApplyFilters(yearFrom.toInt(),yearTo.toInt(),sliderPosition))
                onFiltersApplied()
            },
            modifier = Modifier
                .fillMaxWidth(0.7f)
                .align(Alignment.CenterHorizontally),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF9C27B0),
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(50),
            contentPadding = PaddingValues(vertical = 12.dp)
        ){
            Text(text = "Apply Filters", style = MaterialTheme.typography.titleMedium)
        }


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
            },
            state = state
        )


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
                LazyColumn(
                    modifier = Modifier.fillMaxSize()
                ) {
                    itemsIndexed(
                        items = state.movies,
                        key = { _, movieItem -> movieItem.imdbId }
                    ) { index, movieItem ->
                        val backgroundColor = if (index % 2 == 0) {
                            Color.Transparent
                        } else {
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
    onSortSelected: (String) -> Unit,
    state: MovieCatalogListContract.UiState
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
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ){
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
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = "${state.totalResults} movies found",
            style = MaterialTheme.typography.bodySmall,
            color = Color.Gray,
            modifier = Modifier.padding(start = 8.dp)
        )

    }


}

fun updateYear(current: String, delta: Int): String {
    val currentYear = current.toIntOrNull() ?: 1920
    val newYear = (currentYear + delta).coerceIn(1920, 2026)
    return newYear.toString()
}