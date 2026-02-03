package com.skyme32.calsnap.navigation

sealed interface Destination {
    data object Home : Destination
    data object Form : Destination
}