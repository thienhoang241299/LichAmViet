package com.lichamviet.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lichamviet.app.data.CalendarEvent
import com.lichamviet.app.lunar.DayDetail
import com.lichamviet.app.lunar.DayQuality
import com.lichamviet.app.lunar.VietnameseCalendarEngine
import com.lichamviet.app.ui.theme.CrimsonPrimary
import com.lichamviet.app.ui.theme.GoldAccent
import com.lichamviet.app.ui.theme.JadeGood
import com.lichamviet.app.ui.theme.JadeGoodBg
import com.lichamviet.app.ui.theme.SlateBad
import com.lichamviet.app.ui.theme.SlateBadBg
import java.util.Calendar

@Composable
fun MonthScreen(
    displayedMonth: Int,
    displayedYear: Int,
    selectedDetail: DayDetail,
    events: List<CalendarEvent>,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSelectDate: (day: Int, month: Int, year: Int) -> Unit,
    onOpenSelectedDay: () -> Unit
) {
    val today = Calendar.getInstance()
    val todayDay = today.get(Calendar.DAY_OF_MONTH)
    val todayMonth = today.get(Calendar.MONTH) + 1
    val todayYear = today.get(Calendar.YEAR)

    val firstOfMonth = Calendar.getInstance().apply {
        set(displayedYear, displayedMonth - 1, 1, 12, 0, 0)
    }
    val daysInMonth = firstOfMonth.getActualMaximum(Calendar.DAY_OF_MONTH)
    // Đổi sang T2=0 .. CN=6
    val firstDayOffset = (firstOfMonth.get(Calendar.DAY_OF_WEEK) + 5) % 7
    val totalCells = ((firstDayOffset + daysInMonth + 6) / 7) * 7
    val weekHeaders = listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Điều hướng tháng
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onPreviousMonth) {
                    Icon(Icons.Default.ChevronLeft, contentDescription = "Tháng trước")
                }
                Text(
                    text = "Tháng $displayedMonth / $displayedYear",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onNextMonth) {
                    Icon(Icons.Default.ChevronRight, contentDescription = "Tháng sau")
                }
            }
        }

        // Lưới lịch tháng
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    weekHeaders.forEachIndexed { idx, label ->
                        Text(
                            text = label,
                            modifier = Modifier
                                .weight(1f)
                                .padding(vertical = 6.dp),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (idx == 6) CrimsonPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                for (row in 0 until totalCells / 7) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        for (col in 0 until 7) {
                            val cellIdx = row * 7 + col
                            val dayNum = cellIdx - firstDayOffset + 1
                            if (dayNum < 1 || dayNum > daysInMonth) {
                                Spacer(modifier = Modifier.weight(1f).aspectRatio(0.92f))
                            } else {
                                val detail = VietnameseCalendarEngine.getDayDetail(
                                    dayNum, displayedMonth, displayedYear
                                )
                                val isToday = dayNum == todayDay && displayedMonth == todayMonth && displayedYear == todayYear
                                val isSelected = dayNum == selectedDetail.solarDay &&
                                    displayedMonth == selectedDetail.solarMonth &&
                                    displayedYear == selectedDetail.solarYear
                                val isSpecialLunar = detail.lunar.day == 1 || detail.lunar.day == 15
                                val hasEvent = events.any {
                                    it.matchesSolarDate(
                                        dayNum, displayedMonth, displayedYear,
                                        detail.lunar.day, detail.lunar.month, detail.lunar.year, detail.lunar.isLeapMonth
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(0.92f)
                                        .padding(2.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            when {
                                                isSelected -> CrimsonPrimary
                                                isToday -> CrimsonPrimary.copy(alpha = 0.12f)
                                                else -> Color.Transparent
                                            }
                                        )
                                        .clickable { onSelectDate(dayNum, displayedMonth, displayedYear) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = "$dayNum",
                                            fontSize = 15.sp,
                                            fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Medium,
                                            color = when {
                                                isSelected -> Color.White
                                                col == 6 || detail.solarHoliday != null || detail.lunarHoliday != null -> CrimsonPrimary
                                                else -> MaterialTheme.colorScheme.onSurface
                                            }
                                        )
                                        Text(
                                            text = VietnameseCalendarEngine.formatShortLunar(detail.lunar),
                                            fontSize = 9.sp,
                                            fontWeight = if (isSpecialLunar) FontWeight.Bold else FontWeight.Normal,
                                            color = when {
                                                isSelected -> Color.White.copy(alpha = 0.9f)
                                                isSpecialLunar -> CrimsonPrimary
                                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                                            }
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Box(
                                                modifier = Modifier
                                                    .size(4.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        when {
                                                            isSelected -> Color.White.copy(alpha = 0.85f)
                                                            detail.quality == DayQuality.HOANG_DAO -> JadeGood
                                                            else -> Color(0xFFB8B0A6)
                                                        }
                                                    )
                                            )
                                            if (hasEvent) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(4.dp)
                                                        .clip(CircleShape)
                                                        .background(if (isSelected) Color(0xFFFFE082) else GoldAccent)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LegendDot(JadeGood, "Hoàng đạo")
                    Spacer(Modifier.width(14.dp))
                    LegendDot(Color(0xFFB8B0A6), "Hắc đạo")
                    Spacer(Modifier.width(14.dp))
                    LegendDot(GoldAccent, "Có sự kiện")
                }
            }
        }

        // Thẻ tóm tắt ngày đang chọn
        val isGood = selectedDetail.quality == DayQuality.HOANG_DAO
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "${selectedDetail.dayOfWeekName}, ${selectedDetail.solarDay}/${selectedDetail.solarMonth}/${selectedDetail.solarYear}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Âm lịch: ${selectedDetail.lunar.day}/${selectedDetail.lunar.month}${if (selectedDetail.lunar.isLeapMonth) " (nhuận)" else ""} • Ngày ${selectedDetail.canChiDay}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        color = if (isGood) JadeGoodBg else SlateBadBg,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = if (isGood) "Hoàng đạo" else "Hắc đạo",
                            color = if (isGood) JadeGood else SlateBad,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                val holiday = listOfNotNull(selectedDetail.lunarHoliday, selectedDetail.solarHoliday).joinToString(" • ")
                if (holiday.isNotBlank()) {
                    Text(holiday, color = CrimsonPrimary, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                }
                Button(
                    onClick = onOpenSelectedDay,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
                ) {
                    Text("Xem chi tiết ngày tốt / xấu")
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
