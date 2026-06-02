package com.example.mymoviecatalogapp.ui.screens.quiz

import androidx.compose.runtime.Composable

@Composable
expect fun SystemBackHandler(enabled: Boolean, onBack: () -> Unit)
