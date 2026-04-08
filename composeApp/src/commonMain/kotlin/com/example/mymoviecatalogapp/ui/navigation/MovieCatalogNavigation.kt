package com.example.mymoviecatalogapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.mymoviecatalogapp.ui.screens.details.MovieDetailsScreen
import com.example.mymoviecatalogapp.ui.screens.list.MovieCatalogListScreen
import com.example.mymoviecatalogapp.ui.screens.list.MovieCatalogListViewModel
import org.koin.compose.viewmodel.koinViewModel


@Composable
fun MovieCatalogNavigation(
    startDestination: String,
){

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = startDestination
    ){
        composable(
            route = "movieCatalog"
        ) {
            val viewModel = koinViewModel<MovieCatalogListViewModel>()

            // TODO Movie Catalog screen
            MovieCatalogListScreen(
                viewModel = viewModel,
                onMovieClick = {
                    navController.navigateToMoviesDetails(movieId = it)
                }
            )
        }

        composable(
            route = "movieCatalog/{$MOVIE_ID}",
            arguments = listOf(
                navArgument(MOVIE_ID){
                    type = NavType.StringType
                    nullable = false
                }
            )
        ) {
            MovieDetailsScreen(
                onClose = {
                    navController.navigateUp()
                }
            )
        }
    }
}

private fun NavController.navigateToMoviesDetails(movieId: String){
    navigate("movieCatalog/$movieId")
}

const val MOVIE_ID = "movieId"