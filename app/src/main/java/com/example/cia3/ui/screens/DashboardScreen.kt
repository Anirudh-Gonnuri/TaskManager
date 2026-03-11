package com.example.cia3.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Pending
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Rocket
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cia3.data.Task
import com.example.cia3.ui.theme.Accent
import com.example.cia3.ui.theme.CardRed
import com.example.cia3.ui.theme.GlassWhite
import com.example.cia3.ui.theme.PillActive
import com.example.cia3.ui.theme.PillInactive
import com.example.cia3.ui.theme.Primary
import com.example.cia3.ui.theme.PrimaryDark
import com.example.cia3.ui.theme.PrimaryLight
import com.example.cia3.ui.theme.PriorityHigh
import com.example.cia3.ui.theme.PriorityLow
import com.example.cia3.ui.theme.PriorityMedium
import com.example.cia3.ui.theme.Secondary
import com.example.cia3.ui.theme.Success
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
    tasks: List<Task>,
    totalCount: Int,
    completedCount: Int,
    pendingCount: Int,
    onToggleCompletion: (Task) -> Unit,
    modifier: Modifier = Modifier
) {
    val completionRate = if (totalCount > 0) completedCount.toFloat() / totalCount else 0f
    val highPriorityCount = tasks.count { it.priority == "High" && !it.isCompleted }

    // Filter state
    var selectedFilter by remember { mutableIntStateOf(1) }
    val todayDate = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()) }

    val filteredTasks = when (selectedFilter) {
        1 -> tasks.filter { it.dueDate == todayDate && !it.isCompleted }
        else -> tasks.filter { !it.isCompleted }
    }

    // Time-aware greeting
    val hour = remember { Calendar.getInstance().get(Calendar.HOUR_OF_DAY) }
    val greeting = remember {
        when (hour) {
            in 5..11 -> "Good Morning ☀️"
            in 12..16 -> "Good Afternoon 🌤️"
            in 17..20 -> "Good Evening 🌅"
            else -> "Good Night 🌙"
        }
    }

    // Sort filtered tasks by time
    val sortedFiltered = remember(filteredTasks) {
        filteredTasks.sortedBy { parseTimeToMinutes(it.dueTime) }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // ── Day & Greeting ──
        item {
            val dayName = remember { SimpleDateFormat("EEEE", Locale.getDefault()).format(Date()) }
            val dateFormatted = remember { SimpleDateFormat("dd MMMM, yyyy", Locale.getDefault()).format(Date()) }

            Column {
                Text(
                    greeting,
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "$dayName, $dateFormatted",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // ── Quick Summary Bar ──
        item {
            Box(
                Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                if (completionRate >= 0.8f) Success.copy(alpha = 0.1f)
                                else if (pendingCount > 5) Primary.copy(alpha = 0.1f)
                                else Accent.copy(alpha = 0.08f),
                                Color.Transparent
                            )
                        )
                    )
                    .border(1.dp, Color(0xFFF0F0F0), RoundedCornerShape(20.dp))
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        if (completionRate >= 0.8f) Icons.Filled.TrendingUp
                        else if (pendingCount == 0 && totalCount > 0) Icons.Outlined.EmojiEvents
                        else Icons.Outlined.WbSunny,
                        null, Modifier.size(20.dp),
                        tint = if (completionRate >= 0.8f) Success else Primary
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        when {
                            totalCount == 0 -> "Start your day! Create your first task."
                            pendingCount == 0 -> "All tasks done! Great work today 🎉"
                            completionRate >= 0.8f -> "Almost there! Just $pendingCount left."
                            highPriorityCount > 0 -> "$highPriorityCount urgent task${if (highPriorityCount > 1) "s" else ""} need attention"
                            else -> "You have $pendingCount task${if (pendingCount > 1) "s" else ""} remaining today"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // ── Filter Tabs ──
        item {
            val todayCount = tasks.count { it.dueDate == todayDate && !it.isCompleted }
            val allPending = tasks.count { !it.isCompleted }
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilterPill("All pending", allPending, selectedFilter == 0) { selectedFilter = 0 }
                FilterPill("Today", todayCount, selectedFilter == 1) { selectedFilter = 1 }
            }
        }

        // ── Task Cards ──
        if (sortedFiltered.isNotEmpty()) {
            item {
                Text(
                    if (selectedFilter == 1) "Today's Tasks" else "All Pending Tasks",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            items(sortedFiltered.take(6), key = { it.taskId }) { task ->
                RedTaskCard(task = task, onToggle = { onToggleCompletion(task) })
            }
            if (sortedFiltered.size > 6) {
                item {
                    Text(
                        "+${sortedFiltered.size - 6} more tasks",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            item {
                Box(
                    Modifier.fillMaxWidth().height(140.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(Color.White)
                        .border(1.dp, Color(0xFFF0F0F0), RoundedCornerShape(28.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Outlined.EmojiEvents, null, Modifier.size(40.dp), tint = Accent)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            if (selectedFilter == 1) "No tasks for today!" else "All caught up! 🎉",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // ── Progress Ring ──
        item {
            Box(
                modifier = Modifier.fillMaxWidth()
                    .shadow(6.dp, RoundedCornerShape(28.dp), spotColor = Color.Black.copy(alpha = 0.04f))
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color.White)
                    .border(1.dp, Color(0xFFF0F0F0), RoundedCornerShape(28.dp))
                    .padding(24.dp)
            ) {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Overall Progress", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(20.dp))

                    Box(Modifier.size(130.dp), contentAlignment = Alignment.Center) {
                        var target by remember { mutableFloatStateOf(0f) }
                        LaunchedEffect(completionRate) { target = completionRate }
                        val anim by animateFloatAsState(target, tween(1200, easing = FastOutSlowInEasing), label = "p")

                        Canvas(Modifier.fillMaxSize()) {
                            val sw = 12.dp.toPx()
                            val pad = sw / 2
                            val arcSize = Size(size.width - sw, size.height - sw)
                            drawArc(Color(0xFFF0F0F0), -90f, 360f, false, Offset(pad, pad), arcSize, style = Stroke(sw, cap = StrokeCap.Round))
                            if (anim > 0f) {
                                drawArc(
                                    Brush.sweepGradient(listOf(Primary, PrimaryLight, Primary)),
                                    -90f, 360f * anim, false, Offset(pad, pad), arcSize,
                                    style = Stroke(sw, cap = StrokeCap.Round)
                                )
                            }
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${(completionRate * 100).toInt()}%", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Primary)
                            Text("done", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // Completion bar
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        MiniStat("Completed", "$completedCount", Success)
                        MiniStat("Pending", "$pendingCount", Accent)
                        MiniStat("Total", "$totalCount", Primary)
                    }
                }
            }
        }

        // ── Stats Grid ──
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("Total", "$totalCount", Icons.Filled.TaskAlt, Primary, Modifier.weight(1f))
                StatCard("Done", "$completedCount", Icons.Filled.CheckCircle, Success, Modifier.weight(1f))
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("Pending", "$pendingCount", Icons.Filled.Pending, Accent, Modifier.weight(1f))
                StatCard("Urgent", "$highPriorityCount", Icons.Outlined.Rocket, PrimaryLight, Modifier.weight(1f))
            }
        }

        item { Spacer(Modifier.height(80.dp)) }
    }
}

// ── Mini stat label under progress ──
@Composable
private fun MiniStat(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = color)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

// ── Filter pill ──
@Composable
private fun FilterPill(label: String, count: Int, selected: Boolean, onClick: () -> Unit) {
    val bg by animateColorAsState(if (selected) PillActive else PillInactive, tween(250), label = "pb")
    val tc by animateColorAsState(if (selected) Color.White else MaterialTheme.colorScheme.onSurface, tween(250), label = "pt")
    val cc by animateColorAsState(if (selected) Color.White.copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurfaceVariant, tween(250), label = "pc")

    Box(
        Modifier.clip(RoundedCornerShape(50.dp))
            .background(bg)
            .border(if (selected) 0.dp else 1.dp, if (selected) Color.Transparent else Color(0xFFE8E8E8), RoundedCornerShape(50.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, color = tc)
            Spacer(Modifier.width(6.dp))
            Text("($count)", style = MaterialTheme.typography.bodyMedium, color = cc)
        }
    }
}

// ── Red task card ──
@Composable
private fun RedTaskCard(task: Task, onToggle: () -> Unit) {
    val priorityColor = when (task.priority) {
        "High" -> PriorityHigh; "Medium" -> PriorityMedium; else -> PriorityLow
    }

    Box(
        modifier = Modifier.fillMaxWidth()
            .shadow(10.dp, RoundedCornerShape(24.dp), spotColor = CardRed.copy(alpha = 0.25f))
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(listOf(CardRed, PrimaryDark)))
            .padding(18.dp)
    ) {
        Column {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                if (task.dueTime.isNotBlank()) {
                    Box(
                        Modifier.clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.25f))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.AccessTime, null, Modifier.size(13.dp), tint = Color.White)
                            Spacer(Modifier.width(4.dp))
                            Text(task.dueTime, style = MaterialTheme.typography.labelMedium, color = Color.White)
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                }
                Box(
                    Modifier.clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.15f))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(task.dueDate, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
                }
                Spacer(Modifier.weight(1f))
                Box(Modifier.size(8.dp).clip(CircleShape).background(priorityColor).border(1.dp, Color.White.copy(alpha = 0.4f), CircleShape))
            }

            Spacer(Modifier.height(12.dp))

            Text(
                task.title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 26.sp
            )

            if (task.description.isNotBlank()) {
                Spacer(Modifier.height(3.dp))
                Text(task.description, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.6f), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }

            Spacer(Modifier.height(14.dp))

            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.clip(RoundedCornerShape(20.dp))
                        .background(Color.White.copy(alpha = 0.25f))
                        .clickable(onClick = onToggle)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(22.dp).clip(CircleShape).background(CardRed), contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.CheckCircleOutline, null, Modifier.size(14.dp), tint = Color.White)
                        }
                        Spacer(Modifier.width(8.dp))
                        Text("Mark done", style = MaterialTheme.typography.labelMedium, color = Color.White)
                        Spacer(Modifier.width(6.dp))
                        Text("›››", style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = 0.4f))
                    }
                }
                Spacer(Modifier.weight(1f))
                Box(
                    Modifier.size(36.dp).clip(CircleShape).background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Edit, null, Modifier.size(15.dp), tint = CardRed)
                }
            }
        }
    }
}

@Composable
private fun StatCard(title: String, value: String, icon: ImageVector, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .shadow(3.dp, RoundedCornerShape(20.dp), spotColor = Color.Black.copy(alpha = 0.04f))
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White)
            .border(1.dp, Color(0xFFF0F0F0), RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Column {
            Box(
                Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(color.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, title, tint = color, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(title, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
