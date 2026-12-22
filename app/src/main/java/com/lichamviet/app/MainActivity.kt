package com.lichamviet.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.lichamviet.app.data.EventRepository
import com.lichamviet.app.lunar.VietnameseCalendarEngine
import com.lichamviet.app.notification.ReminderScheduler
import com.lichamviet.app.ui.screens.DayScreen
import com.lichamviet.app.ui.screens.EventsScreen
import com.lichamviet.app.ui.screens.MonthScreen
import com.lichamviet.app.ui.theme.LichAmVietTheme
import com.lichamviet.app.widget.LichAmWidgetUpdater
import java.util.Calendar

class MainActivity : ComponentActivity() {
    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* ignore */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        ReminderScheduler.ensureNotificationChannel(this)
        ReminderScheduler.scheduleDailyChecks(this)
        LichAmWidgetUpdater.updateAllWidgets(this)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        val eventRepo = EventRepository(applicationContext)

        setContent {
            LichAmVietTheme {
                LichAmVietApp(eventRepo = eventRepo)
            }
        }
    }
}

@Composable
private fun LichAmVietApp(eventRepo: EventRepository) {
    val events by eventRepo.events.collectAsState()
    val today = remember { Calendar.getInstance() }

    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedYear by remember { mutableIntStateOf(today.get(Calendar.YEAR)) }
    var selectedMonth by remember { mutableIntStateOf(today.get(Calendar.MONTH) + 1) }
    var selectedDay by remember { mutableIntStateOf(today.get(Calendar.DAY_OF_MONTH)) }

    var displayedMonth by remember { mutableIntStateOf(selectedMonth) }
    var displayedYear by remember { mutableIntStateOf(selectedYear) }
    var openAddEventDialog by remember { mutableStateOf(false) }

    val selectedDetail = remember(selectedDay, selectedMonth, selectedYear) {
        VietnameseCalendarEngine.getDayDetail(selectedDay, selectedMonth, selectedYear)
    }

    val eventsForSelectedDay = remember(events, selectedDetail) {
        events.filter {
            it.matchesSolarDate(
                selectedDetail.solarDay,
                selectedDetail.solarMonth,
                selectedDetail.solarYear,
                selectedDetail.lunar.day,
                selectedDetail.lunar.month,
                selectedDetail.lunar.year,
                selectedDetail.lunar.isLeapMonth
            )
        }
    }

    fun shiftSelectedDay(deltaDays: Int) {
        val cal = Calendar.getInstance().apply {
            set(selectedYear, selectedMonth - 1, selectedDay, 12, 0, 0)
            add(Calendar.DAY_OF_YEAR, deltaDays)
        }
        selectedDay = cal.get(Calendar.DAY_OF_MONTH)
        selectedMonth = cal.get(Calendar.MONTH) + 1
        selectedYear = cal.get(Calendar.YEAR)
        displayedMonth = selectedMonth
        displayedYear = selectedYear
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Today, contentDescription = null) },
                    label = { Text("Lịch ngày") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.CalendarMonth, contentDescription = null) },
                    label = { Text("Lịch tháng") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.EventNote, contentDescription = null) },
                    label = { Text("Sự kiện") }
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (selectedTab) {
                0 -> DayScreen(
                    detail = selectedDetail,
                    events = eventsForSelectedDay,
                    onPreviousDay = { shiftSelectedDay(-1) },
                    onNextDay = { shiftSelectedDay(1) },
                    onGoToday = {
                        val now = Calendar.getInstance()
                        selectedDay = now.get(Calendar.DAY_OF_MONTH)
                        selectedMonth = now.get(Calendar.MONTH) + 1
                        selectedYear = now.get(Calendar.YEAR)
                        displayedMonth = selectedMonth
                        displayedYear = selectedYear
                    },
                    onAddEventForDay = {
                        openAddEventDialog = true
                        selectedTab = 2
                    }
                )

                1 -> MonthScreen(
                    displayedMonth = displayedMonth,
                    displayedYear = displayedYear,
                    selectedDetail = selectedDetail,
                    events = events,
                    onPreviousMonth = {
                        if (displayedMonth == 1) {
                            displayedMonth = 12
                            displayedYear -= 1
                        } else {
                            displayedMonth -= 1
                        }
                    },
                    onNextMonth = {
                        if (displayedMonth == 12) {
                            displayedMonth = 1
                            displayedYear += 1
                        } else {
                            displayedMonth += 1
                        }
                    },
                    onSelectDate = { d, m, y ->
                        selectedDay = d
                        selectedMonth = m
                        selectedYear = y
                    },
                    onOpenSelectedDay = { selectedTab = 0 }
                )

                2 -> EventsScreen(
                    events = events,
                    onAddEvent = { eventRepo.addOrUpdate(it) },
                    onDeleteEvent = { eventRepo.delete(it) },
                    onRequestOpenDialog = openAddEventDialog,
                    defaultSolarDay = selectedDetail.solarDay,
                    defaultSolarMonth = selectedDetail.solarMonth,
                    defaultSolarYear = selectedDetail.solarYear,
                    defaultLunarDay = selectedDetail.lunar.day,
                    defaultLunarMonth = selectedDetail.lunar.month,
                    defaultLunarYear = selectedDetail.lunar.year,
                    onDialogDismissed = { openAddEventDialog = false }
                )
            }
        }
    }
}
