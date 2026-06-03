package com.example.mymoviecatalogapp.ui.screens.quiz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mymoviecatalogapp.data.model.MovieItem
import com.example.mymoviecatalogapp.data.model.quiz.Question
import com.example.mymoviecatalogapp.data.model.quiz.QuestionType
import com.example.mymoviecatalogapp.data.model.quiz.QuizPart
import com.example.mymoviecatalogapp.data.model.quiz.QuizScore
import com.example.mymoviecatalogapp.data.repository.MovieRepository
import com.example.mymoviecatalogapp.data.repository.QuizRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.launch
import kotlin.math.min
import kotlin.math.round

class QuizViewModel(
    private val movieRepository: MovieRepository,
    private val quizRepository: QuizRepository,
): ViewModel() {

    private val _state = MutableStateFlow(value = QuizContract.UiState())

    val state = _state.asStateFlow()

    private var question = emptyList<Question>()
    private var timer: Job? = null
    private fun setState(reducer: QuizContract.UiState.() -> QuizContract.UiState){
        _state.getAndUpdate(reducer)
    }

    private val events = MutableSharedFlow<QuizContract.Intent>()

    fun setEvent(event: QuizContract.Intent) = viewModelScope.launch{
        events.emit(value = event)
    }

    init {
        observeEvents()
    }

    private fun observeEvents() {
        viewModelScope.launch {
            events.collect {
                    intent ->
                when(intent){
                    is QuizContract.Intent.StartQuiz -> {
                        startQuiz()
                    }
                    is QuizContract.Intent.SelectAnswer -> {
                        selectAnswer(intent.answer)
                    }
                    is QuizContract.Intent.RequestExit -> {
                        setState {
                            copy(
                                exit = true,
                            )
                        }
                    }
                    is QuizContract.Intent.CloseExitDialog -> {
                        setState {
                            copy(
                                exit = false,
                            )
                        }
                    }
                    is QuizContract.Intent.LeaveQuiz -> {
                        timer?.cancel()
                        setState {
                            copy(
                                currPart = QuizPart.Intro,
                            )
                        }
                    }
                }
            }
        }
    }

    private fun selectAnswer(answer: String) {
        val current = state.value

        if (current.selectedAnswer != null)
            return

        val currQuestion = question.getOrNull(current.questionPlace) ?: return

        val isCorrect = currQuestion.correctAns == answer

        val correctCount = if(isCorrect) current.correctAns +1 else current.correctAns
        val nextQuestion = current.questionPlace +1

        setState {
            copy(selectedAnswer = answer)
        }

        viewModelScope.launch {
            delay(750)

            if(nextQuestion < question.size && question.getOrNull(nextQuestion) != null){
                setState{
                    copy(
                        questionPlace = nextQuestion,
                        correctAns = correctCount,
                        currentQuestion = question.getOrNull(index = nextQuestion),
                        selectedAnswer = null,
                    )
                }
            }else{
                timer?.cancel()
                setState{
                    copy(
                        correctAns = correctCount,
                        selectedAnswer = null,
                    )
                }
                finishQuiz(finalCorrectCount = correctCount)
            }

        }




    }

    private fun startQuiz() {
        viewModelScope.launch {
            val hasInternet = runCatching {
                movieRepository.fetchMovieCastById("check",1)
            }.isSuccess

            if(!hasInternet){
                setState {
                    copy(
                        error = "Quiz requires an active internet connection to load images and cast data.",

                    )
                }
                return@launch
            }



            val movies = movieRepository.getAllQuizMovies()

            if(movies.size < 10){
                setState {
                    copy(
                        error = "Browse the catalog first to populate your quiz pool.",
                    )
                }
                return@launch
            }

           question = getRandomQuizQuestions(movies)

            setState {
                copy(
                    currPart = QuizPart.Playing,
                    questionPlace = 0,
                    correctAns = 0,
                    duration = 60,
                    score = 0.0,
                    error = null,
                    currentQuestion = question.getOrNull(0),
                )
            }

            startTimer()
        }
    }

    private fun finishQuiz(finalCorrectCount: Int) {
        val current = state.value

        val finalScore = getFinalScore(
            correctAns = finalCorrectCount,
            timeLeft = current.duration,
        )

        setState {
            copy(
                currPart = QuizPart.Finished,
                score = finalScore,
            )
        }

        viewModelScope.launch {
            try{
                val quizScore = QuizScore(
                    score = finalScore,
                    correctAnswers = finalCorrectCount,
                )

                quizRepository.saveQuizScore(quizScore)

            }catch (e: Exception){
                e.printStackTrace()
            }
        }

    }

    private fun getFinalScore(correctAns: Int, timeLeft: Int): Double{
        if(correctAns == 0)
            return .0

        val bto = correctAns.toDouble()
        val pvt = timeLeft.toDouble()
        val mvt = 60.0

        val ubp = min(bto * (9.0+(pvt/mvt)),100.0)

        return round(ubp * 100.0) / 100.0
    }

    private fun startTimer() {
        timer?.cancel()
        timer = viewModelScope.launch {

            while (state.value.duration > 0){
                delay(1000)
                setState {
                    copy(
                        duration = duration-1
                    )
                }
            }

            finishQuiz(state.value.correctAns)
        }
    }

    private suspend fun getRandomQuizQuestions(movies: List<MovieItem>): List<Question>{
        val validMovies = movies.filter { it.posterPath.isNotEmpty() }.shuffled()

        val types = listOf(
            QuestionType.GuessMovieTitle, QuestionType.GuessMovieTitle, QuestionType.GuessMovieTitle,
            QuestionType.GuessMovieYear, QuestionType.GuessMovieYear, QuestionType.GuessMovieYear, QuestionType.GuessMovieYear,
            QuestionType.GuessMovieActor, QuestionType.GuessMovieActor, QuestionType.GuessMovieActor
        ).shuffled()

        val questions = mutableListOf<Question>()




        for(type in types){
            var generate = false
            var ptr = 0

            while(!generate && ptr < movies.size ){

                val movie = validMovies[ptr]
                ptr++
                val question = when (type){
                    QuestionType.GuessMovieTitle -> guessMovieTitleQuestion(movie, movies)
                    QuestionType.GuessMovieYear -> guessMovieYearQuestion(movie)
                    QuestionType.GuessMovieActor -> guessMovieByActorQuestion(movie, movies)
                }
                if (question != null) {
                    if(!questions.any{ it.movieTitle == question.movieTitle}){
                        questions.add(question)
                        generate = true
                    }

                }
            }

        }





        return questions
    }

    private fun guessMovieTitleQuestion(movie: MovieItem, movies: List<MovieItem>) : Question {
        val wrongAns = movies
            .filter { it.imdbId != movie.imdbId }
            .shuffled()
            .take(3)
            .map { it.title }
        val choices = (wrongAns + movie.title).shuffled()

        return Question(
            text = "Guess the movie title",
            type = QuestionType.GuessMovieTitle,
            movieTitle = movie.title,
            correctAns = movie.title,
            choices = choices,
            picture = movie.posterPath,
        )
    }
    private fun guessMovieYearQuestion(movie: MovieItem) : Question {
        val correctAns = movie.year
        var num = 15
        if(correctAns > 2010)
            num = 2025-correctAns
        val randomOffsets = (-15..num).filter { it != 0 }.shuffled()
        val wrongYears = mutableSetOf<String>()

        for (offset in randomOffsets) {
            val calculatedYear = (correctAns + offset).toString()
            if (calculatedYear != correctAns.toString()) {
                wrongYears.add(calculatedYear)
            }
            if (wrongYears.size == 3) break
        }

        val choices = (wrongYears + correctAns.toString()).shuffled()

        return Question(
            text = "Guess the movie year",
            type = QuestionType.GuessMovieYear,
            movieTitle = movie.title,
            correctAns = correctAns.toString(),
            choices = choices,
            picture = movie.posterPath
        )
    }
    private suspend fun guessMovieByActorQuestion(movie: MovieItem, movies: List<MovieItem>) : Question? {
        return try {
            val cast = runCatching {
                movieRepository.fetchMovieCastById(
                    movie.imdbId,
                    1
                )
            }.getOrNull()

            if (cast.isNullOrEmpty() || cast.size < 3)
                return null

            val correctActor = cast
                .take(3)
                .shuffled()
                .first()
                .name

            val wrongActors = mutableSetOf<String>()

            val wrongMovies = movies.filter {
                it.imdbId != movie.imdbId
            }.shuffled()

            for (wrongMovie in wrongMovies) {
                val extraCast = runCatching {
                    movieRepository.fetchMovieCastById(wrongMovie.imdbId, 1)
                }.getOrNull()

                extraCast?.forEach { actor ->
                    if (actor.name != correctActor && !cast.any { it.name == actor.name }) {
                        wrongActors.add(actor.name)
                    }
                }
                if (wrongActors.size >= 3) break
            }

            if (wrongActors.size < 3) return null

            val choices = (wrongActors.take(3) + correctActor).shuffled()

            Question(
                text = "Guess the lead actor",
                type = QuestionType.GuessMovieActor,
                movieTitle = movie.title,
                correctAns = correctActor,
                choices = choices,
                picture = movie.posterPath
            )
        } catch (e: Exception) {
            null
        }
    }

    override fun onCleared() {
        super.onCleared()
        timer?.cancel()
    }


}