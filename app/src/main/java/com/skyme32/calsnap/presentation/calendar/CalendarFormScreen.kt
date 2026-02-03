package com.skyme32.calsnap.presentation.calendar

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.skyme32.calsnap.R
import com.skyme32.calsnap.domain.model.CalendarColor
import com.skyme32.calsnap.domain.model.UserCalendar
import com.skyme32.calsnap.presentation.scan.ScanViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarFormScreen(scanViewModel: ScanViewModel, viewModel: CalendarFormViewModel) {

    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.initForm(
            context = context,
            sessions = scanViewModel.sessions
        )
    }

    LaunchedEffect(Unit) {
        viewModel.uiEvents.collect { event ->
            when (event) {
                is CalendarUiEvent.ShowMessage ->
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = pluralStringResource(
                id = R.plurals.events_to_create,
                count = state.sessions.size,
                state.sessions.size
            ),
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        // --- TITLE ---
        OutlinedTextField(
            value = state.title,
            onValueChange = viewModel::onTitleChange,
            label = { Text(stringResource(R.string.form_title)) },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        // --- DESCRIPTION ---
        OutlinedTextField(
            value = state.description,
            onValueChange = viewModel::onDescriptionChange,
            label = { Text(stringResource(R.string.form_description)) },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // --- COLOR SELECTOR ---
        Text(stringResource(R.string.event_color))
        EventColorPicker(
            colors = state.availableColors,
            selected = state.selectedColor,
            onSelected = { color: CalendarColor ->
                viewModel.onColorSelected(color)
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // --- CALENDAR SELECTOR ---
        CalendarDropdown(
            calendars = state.availableCalendars,
            selected = state.selectedCalendar,
            onSelected = viewModel::onCalendarSelected
        )

        Spacer(modifier = Modifier.height(16.dp))

        // --- VOUCHER SELECTOR ---
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = state.hasVoucher,
                onCheckedChange = viewModel::onVoucherChecked
            )
            Text(stringResource(R.string.use_voucher))
        }

        if (state.hasVoucher) {
            OutlinedTextField(
                value = state.voucherStartIndex,
                onValueChange = viewModel::onVoucherIndexChange,
                label = { Text(stringResource(R.string.voucher_index)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- ERROR ---
        state.errorMessage?.let { error ->
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
fun EventColorPicker(
    colors: List<CalendarColor>,
    selected: CalendarColor?,
    onSelected: (CalendarColor) -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        colors.forEach { item ->
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(item.color)
                    .border(
                        width = if (item == selected) 3.dp else 1.dp,
                        color = if (item == selected)
                            MaterialTheme.colorScheme.primary
                        else Color.Gray,
                        shape = CircleShape
                    )
                    .clickable { onSelected(item) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarDropdown(
    calendars: List<UserCalendar>,
    selected: UserCalendar?,
    onSelected: (UserCalendar) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = selected?.name ?: "",
            onValueChange = {},
            label = { Text(stringResource(R.string.calendar)) },
            readOnly = true,
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            calendars.forEach { calendar ->
                DropdownMenuItem(
                    text = { Text("${calendar.name} (${calendar.accountName})") },
                    onClick = {
                        onSelected(calendar)
                        expanded = false
                    }
                )
            }
        }
    }
}
