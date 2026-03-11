package com.example.cia3.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.outlined.EventBusy
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cia3.data.Task
import com.example.cia3.ui.theme.CardRed
import com.example.cia3.ui.theme.Primary
import com.example.cia3.ui.theme.PrimaryDark
import com.example.cia3.ui.theme.PriorityHigh
import com.example.cia3.ui.theme.PriorityLow
import com.example.cia3.ui.theme.PriorityMedium
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun CalendarScreen(
    tasks: List<Task>,
    onToggleCompletion: (Task) -> Unit,
    modifier: Modifier = Modifier
) {
    var weekOffset by remember { mutableIntStateOf(0) }

    val weekCalendar = remember(weekOffset) {
        Calendar.getInstance().apply {
            add(Calendar.WEEK_OF_YEAR, weekOffset)
            set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY)
        }
    }

    val weekDates = remember(weekOffset) {
        (0..6).map { dayOffset ->
            Calendar.getInstance().apply {
                timeInMillis = weekCalendar.timeInMillis
                add(Calendar.DAY_OF_YEAR, dayOffset)
            }
        }
    }

    val todayCal = remember { Calendar.getInstance() }
    val todayDayOfYear = todayCal.get(Calendar.DAY_OF_YEAR)
    val todayYear = todayCal.get(Calendar.YEAR)

    val todayIndex = remember(weekOffset) {
        if (weekOffset == 0) weekDates.indexOfFirst {
            it.get(Calendar.DAY_OF_YEAR) == todayDayOfYear && it.get(Calendar.YEAR) == todayYear
        }.coerceAtLeast(0) else 0
    }
    var selectedDay by remember(weekOffset) { mutableIntStateOf(todayIndex) }

    val selectedDate = weekDates.getOrNull(selectedDay) ?: weekDates[0]
    val selectedDateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(selectedDate.time)

    val dayTasks = tasks.filter { it.dueDate == selectedDateStr }
        .sortedWith(compareBy { parseTimeToMinutes(it.dueTime) })

    val dayNames = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
    val monthYear = SimpleDateFormat("yyyy, MMMM", Locale.getDefault()).format(selectedDate.time)

    // Current time in minutes for the "now" line
    val nowMinutes = remember { todayCal.get(Calendar.HOUR_OF_DAY) * 60 + todayCal.get(Calendar.MINUTE) }
    val isToday = weekOffset == 0 && selectedDay == todayIndex

    val timeSlots = listOf("8 AM", "9 AM", "10 AM", "11 AM", "12 PM", "1 PM", "2 PM", "3 PM", "4 PM", "5 PM", "6 PM", "7 PM", "8 PM", "9 PM")

    LazyColumn(
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(vertical = 4.dp)
    ) {
        // ── Header ──
        item {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(monthYear, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Color(0xFF000B23))
                    Spacer(Modifier.height(2.dp))
                    Text(
                        SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date()),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF979797)
                    )
                }
                IconButton(onClick = { weekOffset-- }) { Icon(Icons.Filled.ChevronLeft, "Prev", tint = Color(0xFF666666)) }
                IconButton(onClick = { weekOffset = 0 }) {
                    Box(
                        Modifier.clip(RoundedCornerShape(8.dp))
                            .background(if (weekOffset == 0) Primary.copy(alpha = 0.1f) else Color(0xFFF0F0F0))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("Today", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = if (weekOffset == 0) Primary else Color(0xFF666666))
                    }
                }
                IconButton(onClick = { weekOffset++ }) { Icon(Icons.Filled.ChevronRight, "Next", tint = Color(0xFF666666)) }
            }
        }

        // ── Day Names ──
        item {
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                dayNames.forEachIndexed { i, name ->
                    val sel = i == selectedDay
                    Text(name, style = MaterialTheme.typography.labelMedium, fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal, color = if (sel) Primary else Color(0xFF999999), modifier = Modifier.clickable { selectedDay = i })
                }
            }
        }

        // ── Date Circles ──
        item {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                weekDates.forEachIndexed { i, cal ->
                    val num = cal.get(Calendar.DAY_OF_MONTH)
                    val sel = i == selectedDay
                    val tod = weekOffset == 0 && cal.get(Calendar.DAY_OF_YEAR) == todayDayOfYear && cal.get(Calendar.YEAR) == todayYear

                    val bg by animateColorAsState(
                        if (sel) Primary else if (tod) Primary.copy(alpha = 0.08f) else Color.Transparent,
                        tween(200), label = "dbg$i"
                    )

                    // Count tasks for this day
                    val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.time)
                    val dayCount = tasks.count { it.dueDate == dateStr && !it.isCompleted }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            Modifier.size(40.dp).clip(CircleShape).background(bg).clickable { selectedDay = i },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("$num", style = MaterialTheme.typography.titleSmall, fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal, color = if (sel) Color.White else Color(0xFF99999A))
                        }
                        // Task dot indicator
                        if (dayCount > 0) {
                            Spacer(Modifier.height(3.dp))
                            Box(Modifier.size(5.dp).clip(CircleShape).background(if (sel) Primary else Primary.copy(alpha = 0.4f)))
                        } else {
                            Spacer(Modifier.height(8.dp))
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(4.dp)) }

        // ── Summary ──
        item {
            val pending = dayTasks.count { !it.isCompleted }
            val done = dayTasks.count { it.isCompleted }
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    when {
                        dayTasks.isEmpty() -> "Free day"
                        pending == 0 -> "All done!"
                        else -> "$pending pending${if (done > 0) ", $done done" else ""}"
                    },
                    style = MaterialTheme.typography.labelMedium, color = Color(0xFF979797)
                )
            }
        }

        // ── Timeline ──
        items(timeSlots) { slot ->
            val slotMinutes = parseSlotToMinutes(slot)
            val tasksAtSlot = dayTasks.filter { task ->
                val tm = parseTimeToMinutes(task.dueTime)
                tm in (slotMinutes..(slotMinutes + 59))
            }

            // Check if "now" line falls in this slot
            val showNowLine = isToday && nowMinutes in (slotMinutes..(slotMinutes + 59))

            Column {
                HorizontalDivider(color = Color(0xFFE6E8F4), thickness = 0.5.dp)

                Row(
                    Modifier.fillMaxWidth().padding(start = 16.dp, top = 6.dp, bottom = 6.dp)
                        .then(
                            if (showNowLine) Modifier.drawBehind {
                                val fraction = (nowMinutes - slotMinutes) / 60f
                                val y = size.height * fraction
                                drawLine(
                                    color = Color(0xFFE63946),
                                    start = Offset(0f, y),
                                    end = Offset(size.width, y),
                                    strokeWidth = 2.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 4.dp.toPx()))
                                )
                                drawCircle(Color(0xFFE63946), radius = 4.dp.toPx(), center = Offset(0f, y))
                            } else Modifier
                        ),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(slot.lowercase(), style = MaterialTheme.typography.bodySmall, color = Color(0xFF99999A), modifier = Modifier.width(46.dp).padding(top = 4.dp))

                    if (tasksAtSlot.isNotEmpty()) {
                        Column(Modifier.weight(1f).padding(end = 16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            tasksAtSlot.forEach { task -> CalendarTaskCard(task, onToggleCompletion) }
                        }
                    } else {
                        Spacer(Modifier.height(44.dp))
                    }
                }
            }
        }

        // ── Untimed tasks ──
        val untimed = dayTasks.filter { it.dueTime.isBlank() }
        if (untimed.isNotEmpty()) {
            item {
                HorizontalDivider(color = Color(0xFFE6E8F4), thickness = 0.5.dp)
                Text("No time set", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Medium, color = Color(0xFF99999A), modifier = Modifier.padding(start = 16.dp, top = 10.dp, bottom = 4.dp))
            }
            items(untimed, key = { it.taskId }) { task ->
                Box(Modifier.padding(start = 62.dp, end = 16.dp, bottom = 6.dp)) {
                    CalendarTaskCard(task, onToggleCompletion)
                }
            }
        }

        // ── Empty state ──
        if (dayTasks.isEmpty()) {
            item {
                Box(Modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.size(56.dp).clip(CircleShape).background(Color(0xFFF5F5F5)), contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.EventBusy, null, Modifier.size(28.dp), tint = Color(0xFFBBBBBB))
                        }
                        Spacer(Modifier.height(10.dp))
                        Text("No tasks scheduled", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium, color = Color(0xFF99999A))
                        Text("Tap + to add one", style = MaterialTheme.typography.bodySmall, color = Color(0xFFBBBBBB))
                    }
                }
            }
        }

        item { Spacer(Modifier.height(80.dp)) }
    }
}

@Composable
private fun CalendarTaskCard(task: Task, onToggle: (Task) -> Unit) {
    val pc = when (task.priority) { "High" -> PriorityHigh; "Medium" -> PriorityMedium; else -> PriorityLow }
    val isHigh = task.priority == "High"

    Box(
        Modifier.fillMaxWidth()
            .shadow(if (isHigh) 6.dp else 3.dp, RoundedCornerShape(18.dp), spotColor = if (isHigh) CardRed.copy(alpha = 0.2f) else Color.Black.copy(alpha = 0.04f))
            .clip(RoundedCornerShape(18.dp))
            .background(if (isHigh) Brush.linearGradient(listOf(CardRed, PrimaryDark)) else Brush.linearGradient(listOf(Color(0xFFE8E8EA), Color(0xFFF0F0F2))))
            .clickable { onToggle(task) }
            .padding(14.dp)
    ) {
        val tc = if (isHigh) Color.White else Color(0xFF1A1A1A)

        Column {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text(task.dueDate, style = MaterialTheme.typography.labelSmall, color = tc.copy(alpha = 0.7f))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Flag, null, Modifier.size(11.dp), tint = if (isHigh) Color.White.copy(alpha = 0.8f) else pc)
                    Spacer(Modifier.width(3.dp))
                    Text(task.priority, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Medium, color = if (isHigh) Color.White.copy(alpha = 0.8f) else pc)
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(task.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = tc, maxLines = 2, overflow = TextOverflow.Ellipsis, lineHeight = 20.sp)

            if (task.description.isNotBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(task.description, style = MaterialTheme.typography.bodySmall, color = tc.copy(alpha = 0.5f), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }

            if (task.dueTime.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Box(
                    Modifier.clip(RoundedCornerShape(12.dp))
                        .background(if (isHigh) Color.White.copy(alpha = 0.2f) else Color(0xFF0E1014).copy(alpha = 0.08f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.AccessTime, null, Modifier.size(12.dp), tint = tc.copy(alpha = 0.7f))
                        Spacer(Modifier.width(3.dp))
                        Text(task.dueTime, style = MaterialTheme.typography.labelSmall, color = tc.copy(alpha = 0.7f))
                    }
                }
            }
        }
    }
}

// ── Parse "3:00 PM" → minutes since midnight ──
internal fun parseTimeToMinutes(time: String): Int {
    if (time.isBlank()) return Int.MAX_VALUE
    return try {
        val parts = time.uppercase().trim().split(" ")
        val isPM = parts.getOrElse(1) { "AM" } == "PM"
        val hm = parts[0].split(":")
        var hour = hm[0].toIntOrNull() ?: 0
        val min = hm.getOrElse(1) { "0" }.toIntOrNull() ?: 0
        if (isPM && hour != 12) hour += 12
        if (!isPM && hour == 12) hour = 0
        hour * 60 + min
    } catch (_: Exception) { Int.MAX_VALUE }
}

private fun parseSlotToMinutes(slot: String): Int {
    val parts = slot.split(" ")
    var hour = parts[0].toIntOrNull() ?: 0
    val isPM = parts.getOrElse(1) { "AM" }.uppercase() == "PM"
    if (isPM && hour != 12) hour += 12
    if (!isPM && hour == 12) hour = 0
    return hour * 60
}
