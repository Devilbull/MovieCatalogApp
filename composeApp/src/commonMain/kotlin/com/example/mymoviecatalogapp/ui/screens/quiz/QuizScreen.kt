package com.example.mymoviecatalogapp.ui.screens.quiz

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import com.example.mymoviecatalogapp.ui.common.appbar.AppBarIcon


@Composable
fun QuizScreen(
    viewModel: QuizViewModel,
    onBackClick: () -> Unit,
){
    val state by viewModel.state.collectAsState()

    QuizScreen(
        state = state,
        onIntent = {
                intent -> viewModel.setEvent(intent)
        },
        onBackClick = onBackClick,
    )
}



@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuizScreen(
    state: QuizContract.UiState,
    onIntent: (QuizContract.Intent) -> Unit,
    onBackClick: () -> Unit,
){
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(text = "Movie Quiz")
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
                if(state.error != null){
                    Text(
                        text = "Error: ${state.error}",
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
                        Text("Welcome")
                    }
                }

            }
        }
    )
}