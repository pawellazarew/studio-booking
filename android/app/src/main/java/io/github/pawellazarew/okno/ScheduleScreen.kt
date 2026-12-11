package io.github.pawellazarew.okno

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.time.LocalDate

@Composable
fun ScheduleScreen(
    service: Service,
    days: List<LocalDate>,
    day: LocalDate,
    time: String?,
    selectDay: (LocalDate) -> Unit,
    selectTime: (String) -> Unit,
    confirm: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val slots = service.times(day)
    val largeText = LocalDensity.current.fontScale >= 1.4f

    Column(Modifier.fillMaxSize().padding(horizontal = 22.dp)) {
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(top = 8.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(service.title, color = colors.primary, style = MaterialTheme.typography.labelLarge)
                Text(
                    "Дата и время",
                    Modifier.semantics { heading() },
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold
                )
                Text(day.formatted("LLLL yyyy").capitalizeRussian(), color = colors.onSurfaceVariant)
            }
            Dates(days, day, selectDay)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Свободное время",
                    Modifier.semantics { heading() },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                if (slots.isEmpty()) {
                    Surface(color = colors.surface, shape = RoundedCornerShape(16.dp)) {
                        Column(Modifier.fillMaxWidth().padding(16.dp)) {
                            Text("В этот день нет свободного времени", style = MaterialTheme.typography.titleMedium)
                            val next = day.plusDays(1)
                            TextButton(onClick = { selectDay(next) }) {
                                Text("Ближайшая дата · ${next.formatted("d MMMM")}")
                            }
                        }
                    }
                } else {
                    SlotGrid(slots, time, columns = if (largeText) 2 else 3, selectTime)
                }
            }
            if (largeText) Summary(service, day, time, confirm)
        }
        if (!largeText) {
            Box(Modifier.padding(vertical = 12.dp)) { Summary(service, day, time, confirm) }
        }
    }
}

@Composable
private fun Dates(days: List<LocalDate>, day: LocalDate, select: (LocalDate) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val state = rememberLazyListState()
    LaunchedEffect(day, days) {
        val index = days.indexOf(day)
        val layout = state.layoutInfo
        val fullyVisible = layout.visibleItemsInfo.any {
            it.index == index && it.offset >= layout.viewportStartOffset &&
                it.offset + it.size <= layout.viewportEndOffset
        }
        if (index >= 0 && !fullyVisible) {
            state.scrollToItem(index)
        }
    }

    LazyRow(state = state, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
        items(days, key = { it.toString() }) { date ->
            val selected = date == day
            val label = date.formatted("EEEE d MMMM")
            Surface(
                modifier = Modifier.widthIn(min = 48.dp),
                color = if (selected) colors.primary else colors.surface,
                contentColor = if (selected) colors.onPrimary else colors.onSurface,
                shape = RoundedCornerShape(14.dp),
                border = if (selected) null else BorderStroke(1.dp, colors.outlineVariant)
            ) {
                Column(
                    Modifier.selectable(selected = selected, role = Role.Button, onClick = { select(date) })
                        .semantics { contentDescription = label }
                        .heightIn(min = 66.dp).padding(horizontal = 6.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(date.formatted("EEE").capitalizeRussian(), style = MaterialTheme.typography.labelMedium)
                    Text(date.dayOfMonth.toString(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun SlotGrid(slots: List<String>, time: String?, columns: Int, select: (String) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val chipColors = FilterChipDefaults.filterChipColors(
        containerColor = colors.surface,
        labelColor = colors.onSurface,
        selectedContainerColor = colors.primaryContainer,
        selectedLabelColor = colors.primary,
        selectedLeadingIconColor = colors.primary
    )

    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
        slots.chunked(columns).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { slot ->
                    val selected = slot == time
                    FilterChip(
                        selected = selected,
                        onClick = { select(slot) },
                        label = { Text(slot, Modifier.padding(vertical = 6.dp), textAlign = TextAlign.Center) },
                        modifier = Modifier.weight(1f),
                        leadingIcon = if (selected) {
                            { Icon(Icons.Filled.Check, contentDescription = null, Modifier.size(15.dp)) }
                        } else null,
                        colors = chipColors,
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true, selected = selected,
                            borderColor = colors.outlineVariant, selectedBorderColor = colors.primary,
                            selectedBorderWidth = 2.dp
                        )
                    )
                }
                repeat(columns - row.size) { Box(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun Summary(service: Service, day: LocalDate, time: String?, confirm: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text("${service.title} · ${service.formattedPrice}", fontWeight = FontWeight.SemiBold)
            if (time != null) {
                Text(
                    "${day.formatted("d MMMM")} в $time · ${service.minutes} мин",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
        Button(onClick = confirm, enabled = time != null, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
            Text("Подтвердить")
        }
    }
}
