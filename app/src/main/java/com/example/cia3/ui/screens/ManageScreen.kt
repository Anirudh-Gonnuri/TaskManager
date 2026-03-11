package com.example.cia3.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.RemoveCircle
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.cia3.data.Task
import com.example.cia3.ui.theme.CardRed
import com.example.cia3.ui.theme.PrimaryDark
import com.example.cia3.ui.theme.PriorityHigh
import com.example.cia3.ui.theme.PriorityLow
import com.example.cia3.ui.theme.PriorityMedium
import com.example.cia3.ui.theme.Success

@Composable
fun ManageScreen(
    tasks: List<Task>,
    onDeleteTask: (Task) -> Unit,
    modifier: Modifier = Modifier
) {
    var taskToDelete by remember { mutableStateOf<Task?>(null) }

    if (taskToDelete != null) {
        AlertDialog(
            onDismissRequest = { taskToDelete = null },
            shape = RoundedCornerShape(24.dp),
            containerColor = Color.White,
            title = { Text("Delete Task", fontWeight = FontWeight.Bold) },
            text = { Text("Remove \"${taskToDelete?.title}\" permanently? This cannot be undone.") },
            confirmButton = { FilledTonalButton(onClick = { taskToDelete?.let { onDeleteTask(it) }; taskToDelete = null }) { Text("Delete") } },
            dismissButton = { TextButton(onClick = { taskToDelete = null }) { Text("Keep") } }
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // ── Header ──
        item {
            val completed = tasks.count { it.isCompleted }
            val total = tasks.size
            val pct = if (total > 0) completed * 100 / total else 0

            Box(
                Modifier.fillMaxWidth()
                    .shadow(8.dp, RoundedCornerShape(24.dp), spotColor = CardRed.copy(alpha = 0.15f))
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.horizontalGradient(listOf(CardRed, PrimaryDark)))
                    .padding(22.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(48.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.2f)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.CleaningServices, null, tint = Color.White, modifier = Modifier.size(24.dp))
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Manage Tasks", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                        Spacer(Modifier.height(4.dp))
                        Text("$completed of $total completed ($pct%)", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f))
                    }
                }
            }
        }

        if (tasks.isEmpty()) {
            item {
                Box(Modifier.fillMaxWidth().height(180.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.size(72.dp).clip(CircleShape).background(Color(0xFFF5F5F5)), contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.DeleteSweep, null, Modifier.size(36.dp), tint = Color(0xFFCCCCCC))
                        }
                        Spacer(Modifier.height(14.dp))
                        Text("All Clean!", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("No tasks to manage", style = MaterialTheme.typography.bodySmall, color = Color(0xFF999999))
                    }
                }
            }
        } else {
            // Section: Completed
            val completedTasks = tasks.filter { it.isCompleted }
            val pendingTasks = tasks.filter { !it.isCompleted }.sortedBy { parseTimeToMinutes(it.dueTime) }

            if (pendingTasks.isNotEmpty()) {
                item {
                    Text("Pending (${pendingTasks.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
                }
            }
            itemsIndexed(pendingTasks, key = { _, t -> "p${t.taskId}" }) { index, task ->
                AnimatedVisibility(
                    visible = true,
                    enter = slideInVertically(initialOffsetY = { it / 3 }, animationSpec = tween(250, delayMillis = index * 30))
                            + fadeIn(tween(250, delayMillis = index * 30))
                ) { ManageCard(task, false) { taskToDelete = task } }
            }

            if (completedTasks.isNotEmpty()) {
                item {
                    Text("Completed (${completedTasks.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Success, modifier = Modifier.padding(top = 8.dp))
                }
            }
            itemsIndexed(completedTasks, key = { _, t -> "c${t.taskId}" }) { index, task ->
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn(tween(200, delayMillis = index * 20))
                ) { ManageCard(task, true) { taskToDelete = task } }
            }
        }

        item { Spacer(Modifier.height(80.dp)) }
    }
}

@Composable
private fun ManageCard(task: Task, completed: Boolean, onDelete: () -> Unit) {
    val pc = when (task.priority) { "High" -> PriorityHigh; "Medium" -> PriorityMedium; else -> PriorityLow }

    Box(
        Modifier.fillMaxWidth()
            .shadow(if (completed) 1.dp else 2.dp, RoundedCornerShape(18.dp), spotColor = Color.Black.copy(alpha = 0.03f))
            .clip(RoundedCornerShape(18.dp))
            .background(if (completed) Color(0xFFF8F8F8) else Color.White)
            .border(1.dp, if (completed) Color(0xFFEEEEEE) else Color(0xFFF0F0F0), RoundedCornerShape(18.dp))
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Priority or completion indicator
            if (completed) {
                Icon(Icons.Filled.CheckCircle, null, Modifier.size(12.dp), tint = Success)
            } else {
                Box(Modifier.size(10.dp).clip(CircleShape).background(pc))
            }
            Spacer(Modifier.width(10.dp))

            Column(Modifier.weight(1f)) {
                Text(
                    task.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                    color = if (completed) Color(0xFFAAAAAA) else MaterialTheme.colorScheme.onSurface,
                    textDecoration = if (completed) TextDecoration.LineThrough else null
                )
                Spacer(Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CalendarMonth, null, Modifier.size(12.dp), tint = Color(0xFF999999))
                    Spacer(Modifier.width(3.dp))
                    Text(task.dueDate, style = MaterialTheme.typography.labelSmall, color = Color(0xFF999999))
                    if (task.dueTime.isNotBlank()) {
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.Filled.AccessTime, null, Modifier.size(12.dp), tint = Color(0xFF999999))
                        Spacer(Modifier.width(3.dp))
                        Text(task.dueTime, style = MaterialTheme.typography.labelSmall, color = Color(0xFF999999))
                    }
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.Filled.Flag, null, Modifier.size(12.dp), tint = pc)
                }
            }

            IconButton(
                onClick = onDelete,
                colors = IconButtonDefaults.iconButtonColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                modifier = Modifier.size(36.dp)
            ) {
                Icon(Icons.Filled.RemoveCircle, "Delete", Modifier.size(18.dp), tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}
