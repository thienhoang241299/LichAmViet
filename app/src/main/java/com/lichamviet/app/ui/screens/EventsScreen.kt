package com.lichamviet.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.lichamviet.app.data.CalendarEvent
import com.lichamviet.app.ui.theme.CrimsonPrimary
import com.lichamviet.app.ui.theme.JadeGood
import com.lichamviet.app.ui.theme.JadeGoodBg

@Composable
fun EventsScreen(
    events: List<CalendarEvent>,
    onAddEvent: (CalendarEvent) -> Unit,
    onDeleteEvent: (String) -> Unit,
    onRequestOpenDialog: Boolean,
    defaultSolarDay: Int,
    defaultSolarMonth: Int,
    defaultSolarYear: Int,
    defaultLunarDay: Int,
    defaultLunarMonth: Int,
    defaultLunarYear: Int,
    onDialogDismissed: () -> Unit
) {
    var showDialog by remember(onRequestOpenDialog) { mutableStateOf(onRequestOpenDialog) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showDialog = true },
                containerColor = CrimsonPrimary,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Thêm sự kiện")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                text = "Sự kiện & Nhắc lịch",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Hỗ trợ nhắc ngày giỗ, sinh nhật, kỷ niệm theo cả Âm lịch & Dương lịch (nhắc lúc 07:30 sáng).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(14.dp))

            if (events.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.EventNote,
                            contentDescription = null,
                            modifier = Modifier.size(40.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text("Chưa có sự kiện nào", fontWeight = FontWeight.SemiBold)
                        Text(
                            "Nhấn nút + để thêm ngày giỗ, sinh nhật hoặc nhắc việc quan trọng.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(events, key = { it.id }) { event ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = event.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Surface(
                                        color = if (event.isLunar) CrimsonPrimary.copy(alpha = 0.1f) else JadeGoodBg,
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Text(
                                            text = event.formattedDateLabel(),
                                            color = if (event.isLunar) CrimsonPrimary else JadeGood,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    if (event.note.isNotBlank()) {
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = event.note,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                IconButton(onClick = { onDeleteEvent(event.id) }) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Xóa",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        AddEventDialog(
            defaultSolarDay = defaultSolarDay,
            defaultSolarMonth = defaultSolarMonth,
            defaultSolarYear = defaultSolarYear,
            defaultLunarDay = defaultLunarDay,
            defaultLunarMonth = defaultLunarMonth,
            defaultLunarYear = defaultLunarYear,
            onDismiss = {
                showDialog = false
                onDialogDismissed()
            },
            onConfirm = { newEvent ->
                onAddEvent(newEvent)
                showDialog = false
                onDialogDismissed()
            }
        )
    }
}

@Composable
private fun AddEventDialog(
    defaultSolarDay: Int,
    defaultSolarMonth: Int,
    defaultSolarYear: Int,
    defaultLunarDay: Int,
    defaultLunarMonth: Int,
    defaultLunarYear: Int,
    onDismiss: () -> Unit,
    onConfirm: (CalendarEvent) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var isLunar by remember { mutableStateOf(true) }
    var dayText by remember { mutableStateOf(defaultLunarDay.toString()) }
    var monthText by remember { mutableStateOf(defaultLunarMonth.toString()) }
    var yearText by remember { mutableStateOf(defaultLunarYear.toString()) }
    var repeatYearly by remember { mutableStateOf(true) }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Thêm sự kiện / nhắc lịch", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it; errorText = null },
                    label = { Text("Tên sự kiện (vd: Giỗ ông, Sinh nhật)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = isLunar,
                        onClick = {
                            isLunar = true
                            dayText = defaultLunarDay.toString()
                            monthText = defaultLunarMonth.toString()
                            yearText = defaultLunarYear.toString()
                        },
                        label = { Text("Âm lịch") }
                    )
                    FilterChip(
                        selected = !isLunar,
                        onClick = {
                            isLunar = false
                            dayText = defaultSolarDay.toString()
                            monthText = defaultSolarMonth.toString()
                            yearText = defaultSolarYear.toString()
                        },
                        label = { Text("Dương lịch") }
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = dayText,
                        onValueChange = { dayText = it.filter(Char::isDigit).take(2) },
                        label = { Text("Ngày") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = monthText,
                        onValueChange = { monthText = it.filter(Char::isDigit).take(2) },
                        label = { Text("Tháng") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    if (!repeatYearly) {
                        OutlinedTextField(
                            value = yearText,
                            onValueChange = { yearText = it.filter(Char::isDigit).take(4) },
                            label = { Text("Năm") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1.3f)
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = repeatYearly, onCheckedChange = { repeatYearly = it })
                    Text("Lặp lại hàng năm", style = MaterialTheme.typography.bodyMedium)
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Ghi chú (tùy chọn)") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                errorText?.let {
                    Text(it, color = CrimsonPrimary, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val d = dayText.toIntOrNull()
                val m = monthText.toIntOrNull()
                val y = yearText.toIntOrNull() ?: defaultSolarYear
                val maxDay = if (isLunar) 30 else 31
                when {
                    title.isBlank() -> errorText = "Vui lòng nhập tên sự kiện."
                    d == null || d !in 1..maxDay -> errorText = "Ngày không hợp lệ (1-$maxDay)."
                    m == null || m !in 1..12 -> errorText = "Tháng không hợp lệ (1-12)."
                    else -> onConfirm(
                        CalendarEvent(
                            title = title.trim(),
                            note = note.trim(),
                            day = d,
                            month = m,
                            year = y,
                            isLunar = isLunar,
                            repeatYearly = repeatYearly
                        )
                    )
                }
            }) {
                Text("Lưu", color = CrimsonPrimary, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy")
            }
        }
    )
}
