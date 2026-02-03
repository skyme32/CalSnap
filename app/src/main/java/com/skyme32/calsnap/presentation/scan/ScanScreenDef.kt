package com.skyme32.calsnap.presentation.scan

import android.Manifest
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.skyme32.calsnap.R
import com.skyme32.calsnap.navigation.AppScreen
import com.skyme32.calsnap.navigation.Destination
import com.skyme32.calsnap.navigation.ScreenAction
import com.skyme32.calsnap.presentation.calendar.CalendarFormViewModel

@OptIn(ExperimentalMaterial3Api::class)
class ScanScreenDef(
    private val viewModel: ScanViewModel
) : AppScreen {

    override val destination = Destination.Home

    @Composable
    override fun TopBar(
        onAction: (ScreenAction) -> Unit,
        topAppBarColor: TopAppBarColors,
        viewModel: CalendarFormViewModel?
    ) {
        CenterAlignedTopAppBar(
            title = { Text(stringResource(R.string.title_scan_calendar)) },
            colors = topAppBarColor,
            actions = {
                IconButton(onClick = { onAction(ScreenAction.PickPhoto) }) {
                    Icon(Icons.Default.Photo, null)
                }
            },
        )
    }

    @Composable
    @OptIn(ExperimentalPermissionsApi::class)
    override fun Fab(onAction: (ScreenAction) -> Unit) {

        val hasSessions = viewModel.sessions.isNotEmpty()
        val calendarPermissionState =
            rememberPermissionState(Manifest.permission.WRITE_CALENDAR)

        AnimatedVisibility(
            visible = hasSessions,
            enter = fadeIn(animationSpec = tween(durationMillis = 150))
                    + scaleIn(initialScale = 0.4f, animationSpec = tween(durationMillis = 150)),
            exit = fadeOut(animationSpec = tween(100))
                    + scaleOut(targetScale = 0.4f, animationSpec = tween(100)
            )
        ) {
            FloatingActionButton(
                onClick = {
                    if (calendarPermissionState.status.isGranted) {
                        onAction(ScreenAction.GoToForm)
                    } else {
                        calendarPermissionState.launchPermissionRequest()
                    }
                }
            ) {
                Icon(Icons.Default.CalendarMonth, null)
            }
        }
    }

    @Composable
    override fun Content(onAction: (ScreenAction) -> Unit) {
        ScanScreen(viewModel)
    }
}