package com.example.mymoviecatalogapp.ui.screens.quiz

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.mymoviecatalogapp.data.model.quiz.QuestionType
import com.example.mymoviecatalogapp.data.model.quiz.QuizPart
import com.example.mymoviecatalogapp.ui.common.appbar.AppBarIcon


@Composable
fun QuizScreen(
    viewModel: QuizViewModel,
    navigateBack: () -> Unit,
){
    val state by viewModel.state.collectAsState()

    QuizScreen(
        state = state,
        onIntent = {
                intent -> viewModel.setEvent(intent)
        },
        onBackClick = {
            if(state.currPart == QuizPart.Playing){
                viewModel.setEvent(QuizContract.Intent.RequestExit)
            }else{
                navigateBack()
            }
        },
    )
}



@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuizScreen(
    state: QuizContract.UiState,
    onIntent: (QuizContract.Intent) -> Unit,
    onBackClick: () -> Unit,
){
    /*BackHandler {
        if(state.currPart == QuizPart.Playing){
            onIntent(QuizContract.Intent.RequestExit)
        }else{
            onBackClick()
        }
    }*/

    SystemBackHandler(enabled = state.currPart == QuizPart.Playing) {
        onIntent(QuizContract.Intent.RequestExit)
    }

    Scaffold(
        topBar = {
            if(state.currPart != QuizPart.Playing){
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
            }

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

                    QuizErrorScreen(
                        errorMsg = state.error ,
                        onRetry = { onIntent(QuizContract.Intent.StartQuiz) }
                    )
                }else{
                    AnimatedContent(
                        targetState = state.currPart,
                        label = "Quiz animation"
                    ){ currPart ->
                        when(currPart){
                            QuizPart.Intro -> {
                                QuizIntroScreen(
                                    onIntent = onIntent,
                                )
                            }
                            QuizPart.Playing -> {
                                QuizPlayingScreen(
                                    state = state,
                                    onIntent = onIntent,
                                )
                            }
                            QuizPart.Finished -> {
                                QuizFinishedScreen(
                                    state = state,
                                    onIntent = onIntent,
                                )
                            }

                        }
                    }

                    if(state.exit){
                        AlertDialogExample(
                            onDismissRequest = {
                                onIntent(QuizContract.Intent.CloseExitDialog)
                            },
                            onConfirmation = {
                                onIntent(QuizContract.Intent.LeaveQuiz)
                                onIntent(QuizContract.Intent.CloseExitDialog)
                            },
                            dialogTitle = "Abandon quiz?",
                            dialogText = "Your progress will be lost.",
                            icon = Icons.Default.Warning,
                        )
                    }


                }

            }
        }
    )
}

@Composable
fun QuizFinishedScreen(
    state: QuizContract.UiState,
    onIntent: (QuizContract.Intent) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ){
        Text(
            text = "Your final score is : ${state.score}",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF9C27B0),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(20.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .background(Color(0xFF9C27B0).copy(alpha = 0.05f), RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Correct Answers:", color = Color.DarkGray)
                Text(text = "${state.correctAns}/10", fontWeight = FontWeight.Bold, color = Color(0xFF9C27B0))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Incorrect Answers:", color = Color.DarkGray)
                Text(text = "${10 - state.correctAns}/10", fontWeight = FontWeight.Bold, color = Color(0xFFF44336))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Time Left:", color = Color.DarkGray)
                Text(text = "${state.duration}s", fontWeight = FontWeight.Bold, color = Color(0xFF4CAF50))
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
        Button(
            onClick = {
                onIntent(QuizContract.Intent.StartQuiz)
            },
            modifier = Modifier.fillMaxWidth(0.8f),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF9C27B0),
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(50),
            contentPadding = PaddingValues(vertical = 14.dp)
        ) {
            Text(text = "Try again", style = MaterialTheme.typography.titleMedium)
        }


        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                onIntent(QuizContract.Intent.LeaveQuiz)
            },
            modifier = Modifier.fillMaxWidth(0.8f),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF9C27B0),
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(50),
            contentPadding = PaddingValues(vertical = 14.dp)
        ) {
            Text(text = "Intro page", style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
fun QuizPlayingScreen(
    state: QuizContract.UiState,
    onIntent: (QuizContract.Intent) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ){
        val currQuestion = state.currentQuestion ?: return
        Text(
            text = "Time left: 00:${state.duration.toString().padStart(2,'0')}",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF9C27B0),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(20.dp))

        AnimatedContent(
            targetState = state.questionPlace,
            transitionSpec = {
                slideInHorizontally(animationSpec = tween(500)) { width -> width } + fadeIn() togetherWith
                        fadeOut(animationSpec = tween(500))
            },
            label = "Question Animation"
        ){ currQuestionPlace ->

            val isGuessTitle = currQuestion.type == QuestionType.GuessMovieTitle

            Column(horizontalAlignment = Alignment.CenterHorizontally){
                AsyncImage(
                    model = "https://image.tmdb.org/t/p/w342${currQuestion.picture}",
                    contentDescription = currQuestion.movieTitle,
                    modifier = Modifier
                        .size(width = 110.dp, height = 160.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.LightGray)
                        .blur(if (isGuessTitle) 10.dp else 0.dp),
                    contentScale = ContentScale.Crop
                )
                Text(text = "Question ${currQuestionPlace + 1}/10")
                Spacer(modifier = Modifier.height(32.dp))
                Text(
                    text = currQuestion.text,
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(24.dp))

                val choices = currQuestion.choices

                choices.forEach { choice ->

                    val answerColor = when{
                        state.selectedAnswer == null -> Color(0xFF9C27B0)
                        choice == currQuestion.correctAns -> Color(0xFF4CAF50)
                        choice != currQuestion.correctAns -> Color(0xFFF44336)
                        else -> Color(0xFF9C27B0).copy(alpha = 0.3f)
                    }

                    Button(
                        onClick = {
                            onIntent(QuizContract.Intent.SelectAnswer(choice))
                        },
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .padding(vertical = 6.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = answerColor,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Text(
                            text = choice,
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.Center
                        )
                    }

                }

            }

        }

    }
}

@Composable
fun QuizIntroScreen(
    onIntent: (QuizContract.Intent) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ){

        Text(
            text = "Welcome to Movie Quiz do you want to play?",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF9C27B0),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(20.dp))


        Button(
            onClick = {
                onIntent(QuizContract.Intent.StartQuiz)
            },
            modifier = Modifier.fillMaxWidth(0.8f),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF9C27B0),
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(50),
            contentPadding = PaddingValues(vertical = 14.dp)
        ){

            Text(text = "Start", style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
fun AlertDialogExample(
    onDismissRequest: () -> Unit,
    onConfirmation: () -> Unit,
    dialogTitle: String,
    dialogText: String,
    icon: ImageVector,
) {
    AlertDialog(
        icon = {
            Icon(icon, contentDescription = "Example Icon")
        },
        title = {
            Text(text = dialogTitle)
        },
        text = {
            Text(text = dialogText)
        },
        onDismissRequest = {
            onDismissRequest()
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirmation()
                }
            ) {
                Text("Leave quiz")
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    onDismissRequest()
                }
            ) {
                Text("Stay")
            }
        }
    )
}


@Composable
fun QuizErrorScreen(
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
                text = "Cannot Start Quiz",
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