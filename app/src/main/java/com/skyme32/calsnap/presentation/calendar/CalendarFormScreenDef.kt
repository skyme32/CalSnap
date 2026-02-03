package com.skyme32.calsnap.presentation.calendar

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.skyme32.calsnap.R
import com.skyme32.calsnap.navigation.AppScreen
import com.skyme32.calsnap.navigation.Destination
import com.skyme32.calsnap.navigation.ScreenAction
import com.skyme32.calsnap.presentation.scan.ScanViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
class CalendarFormScreenDef(private val scanViewModel: ScanViewModel) : AppScreen {

    override val destination = Destination.Form

    @Composable
    override fun TopBar(
        onAction: (ScreenAction) -> Unit,
        topAppBarColor: TopAppBarColors,
        viewModel: CalendarFormViewModel?
    ) {
        val calendarViewModel = viewModel ?: hiltViewModel<CalendarFormViewModel>()
        val scope = rememberCoroutineScope()

        CenterAlignedTopAppBar(
            title = { Text(stringResource(R.string.title_add_calendar)) },
            colors = topAppBarColor,
            navigationIcon = {
                IconButton(onClick = { onAction(ScreenAction.Back) }) {
                    Icon(Icons.Default.ArrowBackIosNew, null)
                }
            },
            actions = {
                IconButton(onClick = {
                    scope.launch {
                        calendarViewModel .createEvents()
                        onAction(ScreenAction.Done)
                    }
                }) {
                    Icon(Icons.Default.Save, null)
                }
            }
        )
    }

    @Composable
    override fun Fab(onAction: (ScreenAction) -> Unit) {
    }

    @Composable
    override fun Content(onAction: (ScreenAction) -> Unit) {
        val viewModel: CalendarFormViewModel = hiltViewModel()

        CalendarFormScreen(scanViewModel, viewModel)
    }
}