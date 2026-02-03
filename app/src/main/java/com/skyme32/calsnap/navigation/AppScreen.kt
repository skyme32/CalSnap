package com.skyme32.calsnap.navigation

import androidx.compose.material3.TopAppBarColors
import androidx.compose.runtime.Composable
import com.skyme32.calsnap.presentation.calendar.CalendarFormViewModel

interface AppScreen {

    val destination: Destination

    @Composable
    fun TopBar(
        onAction: (ScreenAction) -> Unit,
        topAppBarColor: TopAppBarColors,
        viewModel: CalendarFormViewModel? = null
    )

    @Composable
    fun Fab(onAction: (ScreenAction) -> Unit)

    @Composable
    fun Content(onAction: (ScreenAction) -> Unit)
}