package com.example.mymoviecatalogapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.mymoviecatalogapp.ui.screens.details.MovieDetailsScreen
import com.example.mymoviecatalogapp.ui.screens.details.MovieDetailsViewModel
import com.example.mymoviecatalogapp.ui.screens.list.MovieCatalogListScreen
import com.example.mymoviecatalogapp.ui.screens.list.MovieCatalogListViewModel
import com.example.mymoviecatalogapp.ui.screens.login.LoginScreen
import com.example.mymoviecatalogapp.ui.screens.login.LoginViewModel
import com.example.mymoviecatalogapp.ui.screens.profile.ProfileContract
import com.example.mymoviecatalogapp.ui.screens.profile.ProfileScreen
import com.example.mymoviecatalogapp.ui.screens.profile.ProfileViewModel
import com.example.mymoviecatalogapp.ui.screens.quiz.QuizScreen
import com.example.mymoviecatalogapp.ui.screens.quiz.QuizViewModel
import com.example.mymoviecatalogapp.ui.screens.signUp.SignUpScreen
import com.example.mymoviecatalogapp.ui.screens.signUp.SignUpViewModel
import com.example.mymoviecatalogapp.ui.screens.start.StartingPageScreen
import kotlinx.coroutines.flow.MutableSharedFlow
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.qualifier.named
import org.koin.mp.KoinPlatformTools


@Composable
fun MovieCatalogNavigation(
    startDestination: String,
){

    val navController = rememberNavController()

    val logoutSignal = KoinPlatformTools.defaultContext().get().get<MutableSharedFlow<Boolean>>(qualifier = named("logoutSignal"))

    LaunchedEffect(Unit) {
        logoutSignal.collect { shouldLogout ->
            if (shouldLogout) {
                navController.navigate("start") {
                    popUpTo(0) { inclusive = true }
                }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ){
        composable(
            route = "start"
        ){
            StartingPageScreen(
                onLoginClick = {
                    navController.navigateToLoginScreen()
                },
                onSignUpClick = {
                    navController.navigateToSingUpScreen()
                }
            )
        }

        composable(
            route = "login"
        ){
            val viewModel = koinViewModel<LoginViewModel>()
            LoginScreen(
                viewModel = viewModel,
                onBackClick = {
                    navController.navigateUp()
                },
                onLoginSuccess = {
                    navController.navigate("movieCatalog") {
                        popUpTo("start") {
                            inclusive = true
                        }
                    }
                }
            )

        }
        composable(
            route = "profile"
        ){
            val viewModel = koinViewModel<ProfileViewModel>()
            val state = viewModel.state.collectAsState().value

            LaunchedEffect(Unit) {
                viewModel.setEvent(ProfileContract.Intent.LoadProfileInfo)
            }

            LaunchedEffect(state.isLoggedOut) {
                if (state.isLoggedOut) {
                    navController.navigate("start") {
                        popUpTo("movieCatalog") {
                            inclusive = true
                        }
                    }
                }
            }

            ProfileScreen(
                viewModel = viewModel,
                onBackClick = {
                    navController.navigateUp()
                },
                onMovieClick = { id ->
                    navController.navigateToMoviesDetails(movieId = id)
                }
            )

        }

        composable(
            route = "signUp"
        ){
            val viewModel = koinViewModel<SignUpViewModel>()
            SignUpScreen(
                viewModel = viewModel,
                onBackClick = {
                    navController.navigateUp()
                },
                onSignUpSuccess = {
                    navController.navigate("login") {
                        popUpTo("signUp") {
                            inclusive = true
                        }
                    }
                }
            )

        }

        composable(
            route = "quiz"
        ){
            val viewModel = koinViewModel<QuizViewModel>()
            QuizScreen(
                viewModel = viewModel,
                navigateBack = {
                    navController.navigateUp()
                },

            )

        }


        composable(
            route = "movieCatalog"
        ) {
            val viewModel = koinViewModel<MovieCatalogListViewModel>()


            MovieCatalogListScreen(
                viewModel = viewModel,
                onMovieClick = {
                    navController.navigateToMoviesDetails(movieId = it)
                },
                onProfileClick = {
                  navController.navigate("profile")
                },
                onQuizClick = {
                    navController.navigate("quiz")
                },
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

            val viewModel = koinViewModel<MovieDetailsViewModel>()

            MovieDetailsScreen(
                viewModel = viewModel,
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

private fun NavController.navigateToLoginScreen(){
    navigate("login")
}
private fun NavController.navigateToSingUpScreen(){
    navigate("signUp")
}

const val MOVIE_ID = "movieId"

inline val SavedStateHandle.movieId: String? get() = get(MOVIE_ID)
inline val SavedStateHandle.movieIdOrThrow: String get() = get(MOVIE_ID)
    ?: throw IllegalStateException("$MOVIE_ID is mandatory and can not be null")
