package com.lichamviet.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lichamviet.app.data.CalendarEvent
import com.lichamviet.app.lunar.DayDetail
import com.lichamviet.app.lunar.DayQuality
import com.lichamviet.app.ui.theme.AlertAmber
import com.lichamviet.app.ui.theme.AlertAmberBg
import com.lichamviet.app.ui.theme.CrimsonDark
import com.lichamviet.app.ui.theme.CrimsonPrimary
import com.lichamviet.app.ui.theme.GoldAccent
import com.lichamviet.app.ui.theme.JadeGood
import com.lichamviet.app.ui.theme.JadeGoodBg
import com.lichamviet.app.ui.theme.SlateBad
import com.lichamviet.app.ui.theme.SlateBadBg

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DayScreen(
    detail: DayDetail,
    events: List<CalendarEvent>,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onGoToday: () -> Unit,
    onAddEventForDay: () -> Unit
) {
    val isGoodDay = detail.quality == DayQuality.HOANG_DAO
    val qualityColor = if (isGoodDay) JadeGood else SlateBad
    val qualityBg = if (isGoodDay) JadeGoodBg else SlateBadBg

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Thanh điều hướng ngày
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onPreviousDay) {
                Icon(Icons.Default.ChevronLeft, contentDescription = "Ngày trước")
            }
            OutlinedButton(
                onClick = onGoToday,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Icon(
                    Icons.Default.Today,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = CrimsonPrimary
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    "Hôm nay",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Medium
                )
            }
            IconButton(onClick = onNextDay) {
                Icon(Icons.Default.ChevronRight, contentDescription = "Ngày sau")
            }
        }

        // Tờ lịch bloc chính
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header đỏ son
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(CrimsonPrimary, CrimsonDark)
                            )
                        )
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "THÁNG ${detail.solarMonth} NĂM ${detail.solarYear}",
                                color = Color.White.copy(alpha = 0.9f),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = detail.dayOfWeekName,
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Surface(
                            color = Color.White.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = detail.solarTerm,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                // Ngày Dương lớn + badge Hoàng đạo
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 18.dp, bottom = 14.dp, start = 20.dp, end = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "%02d".format(detail.solarDay),
                        fontSize = 84.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (detail.dayOfWeek == 1 || detail.solarHoliday != null || detail.lunarHoliday != null) {
                            CrimsonPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        lineHeight = 88.sp
                    )

                    Spacer(Modifier.height(6.dp))

                    Surface(
                        color = qualityBg,
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(qualityColor)
                            )
                            Text(
                                text = "${detail.quality.label} • ${detail.qualityStarName}",
                                color = qualityColor,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    // Đánh giá 5 sao
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        repeat(5) { idx ->
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = if (idx < detail.score) GoldAccent else Color(0xFFDAD3C8)
                            )
                        }
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = when (detail.score) {
                                5 -> "Rất tốt"
                                4 -> "Tốt"
                                3 -> "Bình thường"
                                2 -> "Không đẹp"
                                else -> "Nên thận trọng"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Ngày lễ (nếu có)
                    val holidayText = listOfNotNull(detail.lunarHoliday, detail.solarHoliday).joinToString(" • ")
                    if (holidayText.isNotBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            color = CrimsonPrimary.copy(alpha = 0.08f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = holidayText,
                                color = CrimsonPrimary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // Khối Âm lịch & Can Chi
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.Start) {
                            Text(
                                "ÂM LỊCH",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.SemiBold
                            )
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = "${detail.lunar.day}/${detail.lunar.month}",
                                    fontSize = 30.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CrimsonPrimary
                                )
                                if (detail.lunar.isLeapMonth) {
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        "(nhuận)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CrimsonPrimary,
                                        modifier = Modifier.padding(bottom = 5.dp)
                                    )
                                }
                            }
                            Text(
                                "Năm ${detail.canChiYear}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                "Ngày ${detail.canChiDay}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                "Tháng ${detail.canChiMonth}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                "Giờ đầu: ${detail.canChiHourStart}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Lưu ý dân gian (Tam nương / Nguyệt kỵ)
        detail.specialNote?.let { note ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = AlertAmberBg,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, AlertAmber.copy(alpha = 0.25f))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = AlertAmber)
                    Text(
                        text = note,
                        color = AlertAmber,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // Sự kiện cá nhân trong ngày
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
                    Text(
                        "Sự kiện ngày này (${events.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onAddEventForDay, modifier = Modifier.size(32.dp)) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "Thêm sự kiện",
                            tint = CrimsonPrimary
                        )
                    }
                }
                if (events.isEmpty()) {
                    Text(
                        "Chưa có ghi chú hay nhắc lịch nào trong ngày này.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    events.forEach { ev ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(ev.title, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                                if (ev.note.isNotBlank()) {
                                    Text(ev.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Giờ Hoàng Đạo
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Schedule, contentDescription = null, tint = JadeGood, modifier = Modifier.size(20.dp))
                    Text("Giờ Hoàng Đạo (giờ tốt)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    detail.auspiciousHours.filter { it.isAuspicious }.forEach { hour ->
                        Surface(
                            color = JadeGoodBg,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, JadeGood.copy(alpha = 0.25f))
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = hour.branchName,
                                    color = JadeGood,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    text = hour.timeRange,
                                    color = JadeGood.copy(alpha = 0.85f),
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }
                }
            }
        }

        // Hướng xuất hành, Trực & Sao
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Explore, contentDescription = null, tint = CrimsonPrimary, modifier = Modifier.size(20.dp))
                    Text("Xuất hành • Trực • Nhị thập bát tú", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    InfoPill(
                        modifier = Modifier.weight(1f),
                        label = "Hỷ thần",
                        value = detail.hyThanDirection
                    )
                    InfoPill(
                        modifier = Modifier.weight(1f),
                        label = "Tài thần",
                        value = detail.taiThanDirection
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    InfoPill(
                        modifier = Modifier.weight(1f),
                        label = "Trực (${if (detail.trucIsGood) "Tốt" else "Xấu"})",
                        value = detail.trucName,
                        highlightColor = if (detail.trucIsGood) JadeGood else SlateBad
                    )
                    InfoPill(
                        modifier = Modifier.weight(1f),
                        label = "Sao (${if (detail.starInfo.isGood) "Tốt" else "Xấu"})",
                        value = detail.starInfo.fullName,
                        highlightColor = if (detail.starInfo.isGood) JadeGood else SlateBad
                    )
                }
            }
        }

        // Việc nên làm & Kiêng kỵ
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = JadeGood, modifier = Modifier.size(18.dp))
                    Text("Nên làm", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = JadeGood)
                }
                detail.goodActivities.forEach { item ->
                    Text("• $item", style = MaterialTheme.typography.bodySmall)
                }

                Spacer(Modifier.height(2.dp))

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = CrimsonPrimary, modifier = Modifier.size(18.dp))
                    Text("Kiêng kỵ / Hạn chế", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = CrimsonPrimary)
                }
                detail.badActivities.forEach { item ->
                    Text("• $item", style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun InfoPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    highlightColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = highlightColor
            )
        }
    }
}
