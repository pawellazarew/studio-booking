package io.github.pawellazarew.okno

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import java.time.LocalDate

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val preferences = getSharedPreferences("okno", Context.MODE_PRIVATE)

        setContent {
            OknoTheme {
                var bookingData by rememberSaveable { mutableStateOf(preferences.getString("lastBooking", null)) }
                BookingFlow(Booking.decode(bookingData)) { booking ->
                    val encoded = booking.encode()
                    preferences.edit().putString("lastBooking", encoded).apply()
                    bookingData = encoded
                }
            }
        }
    }
}

private enum class Screen { Services, Schedule, Confirmation }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BookingFlow(lastBooking: Booking?, save: (Booking) -> Unit) {
    var screen by rememberSaveable { mutableStateOf(Screen.Services) }
    var service by rememberSaveable { mutableStateOf(Service.Manicure) }
    var selectedDay by rememberSaveable { mutableStateOf<String?>(null) }
    var time by rememberSaveable { mutableStateOf<String?>(null) }

    val upcoming = upcomingDays()
    val day = selectedDay?.let(LocalDate::parse) ?: upcoming.first()
    val days = if (day > upcoming.last()) upcoming + day else upcoming

    val goBack = { screen = Screen.Services }
    BackHandler(enabled = screen != Screen.Services, onBack = goBack)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            if (screen != Screen.Services) {
                TopAppBar(
                    title = {},
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                    navigationIcon = {
                        IconButton(onClick = goBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                        }
                    }
                )
            }
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when (screen) {
                Screen.Services -> ServicesScreen(
                    hasBooking = lastBooking != null,
                    select = { chosen ->
                        if (chosen != service || day < upcoming.first() || selectedDay == null) {
                            service = chosen
                            selectedDay = upcoming.first { chosen.times(it).isNotEmpty() }.toString()
                            time = null
                        }
                        screen = Screen.Schedule
                    },
                    openBooking = { screen = Screen.Confirmation }
                )
                Screen.Schedule -> ScheduleScreen(
                    service = service,
                    days = days,
                    day = day,
                    time = time,
                    selectDay = { newDay ->
                        if (newDay != day) {
                            selectedDay = newDay.toString()
                            time = null
                        }
                    },
                    selectTime = { time = it },
                    confirm = {
                        time?.takeIf { it in service.times(day) }?.let { slot ->
                            save(Booking(service, day, slot))
                            time = null
                            screen = Screen.Confirmation
                        }
                    }
                )
                Screen.Confirmation -> lastBooking?.let { ConfirmationScreen(it, goBack) }
            }
        }
    }
}
