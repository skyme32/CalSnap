package com.skyme32.calsnap.presentation

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.skyme32.calsnap.navigation.Destination
import com.skyme32.calsnap.navigation.ScreenAction
import com.skyme32.calsnap.presentation.calendar.CalendarFormScreenDef
import com.skyme32.calsnap.presentation.scan.ScanScreenDef
import com.skyme32.calsnap.presentation.scan.ScanViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    topAppBarColors: TopAppBarColors,
    viewModel: ScanViewModel = viewModel()
) {
    val currentDestination = remember { mutableStateOf<Destination>(Destination.Home) }
    val galleryLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            uri?.let { viewModel.scanImage(it) }
        }

    val screens = mapOf(
        Destination.Home to ScanScreenDef(viewModel),
        Destination.Form to CalendarFormScreenDef(viewModel)
    )

    val screen = screens[currentDestination.value]!!
    fun handleAction(action: ScreenAction) {
        when (action) {
            ScreenAction.Back -> currentDestination.value = Destination.Home
            ScreenAction.GoToForm -> currentDestination.value = Destination.Form
            ScreenAction.Done -> currentDestination.value = Destination.Home
            ScreenAction.PickPhoto -> galleryLauncher.launch("image/*")
        }
    }

    Scaffold(
        topBar = { screen.TopBar(::handleAction, topAppBarColors) },
        floatingActionButton = { screen.Fab(::handleAction) }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            screen.Content(::handleAction)
        }
    }
}
