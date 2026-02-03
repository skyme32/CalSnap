package com.skyme32.calsnap.navigation

sealed interface ScreenAction {
    data object Back : ScreenAction
    data object PickPhoto : ScreenAction
    data object GoToForm : ScreenAction
    data object Done : ScreenAction
}