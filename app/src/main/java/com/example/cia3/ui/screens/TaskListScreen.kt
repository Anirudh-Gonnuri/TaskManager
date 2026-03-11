package com.example.cia3.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.cia3.data.Task
import com.example.cia3.ui.theme.PriorityHigh
import com.example.cia3.ui.theme.PriorityLow
import com.example.cia3.ui.theme.PriorityMedium
import com.example.cia3.ui.theme.Success
import com.example.cia3.ui.screens.parseTimeToMinutes

@Composable
fun TaskListScreen(
    tasks: List<Task>,
    onEditTask: (Task) -> Unit,
    onDeleteTask: (Task) -> Unit,
    onToggleCompletion: (Task) -> Unit,
    modifier: Modifier = Modifier
) {
    var taskToDelete by remember { mutableStateOf<Task?>(null) }

    // Sort: incomplete first, then by time (earlier times first)
    val sortedTasks = remember(tasks) {
        tasks.sortedWith(compareBy<Task> { it.isCompleted }.thenBy { parseTimeToMinutes(it.dueTime) })
    }

    if (taskToDelete != null) {
        AlertDialog(
            onDismissRequest = { taskToDelete = null },
            shape = RoundedCornerShape(28.dp),
            containerColor = Color.White,
            title = { Text("Delete Task", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) },
            text = { Text("Remove \"${taskToDelete?.title}\" permanently?") },
            confirmButton = {
                FilledTonalButton(onClick = { taskToDelete?.let { onDeleteTask(it) }; taskToDelete = null }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { taskToDelete = null }) { Text("Cancel") } }
        )
    }

    if (sortedTasks.isEmpty()) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .shadow(8.dp, CircleShape, spotColor = Color.Black.copy(alpha = 0.06f))
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(1.dp, Color(0xFFF0F0F0), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.TaskAlt, null, Modifier.size(48.dp), tint = MaterialTheme.colorScheme.primary)
                }
                Spacer(Modifier.height(20.dp))
                Text("No Tasks Yet", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text("Tap + to create your first task", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    } else {
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("Schedule", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        val done = sortedTasks.count { it.isCompleted }
                        Text("$done of ${sortedTasks.size} completed", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.weight(1f))
                    Box(
                        Modifier.clip(RoundedCornerShape(50.dp))
                            .background(MaterialTheme.colorScheme.primary)
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text("${sortedTasks.size}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }

            itemsIndexed(sortedTasks, key = { _, t -> t.taskId }) { index, task ->
                AnimatedVisibility(
                    visible = true,
                    enter = slideInVertically(
                        initialOffsetY = { it },
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
                    ) + fadeIn(tween(300, delayMillis = index * 40))
                ) {
                    ScheduleCard(task, { onEditTask(task) }, { taskToDelete = task }, { onToggleCompletion(task) })
                }
            }

            item { Spacer(Modifier.height(80.dp)) }
        }
    }
}

@Composable
private fun ScheduleCard(
    task: Task,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onToggle: () -> Unit
) {
    val priorityColor = when (task.priority) {
        "High" -> PriorityHigh; "Medium" -> PriorityMedium; else -> PriorityLow
    }

    val bgColor by animateColorAsState(
        if (task.isCompleted) Color(0xFFF8F8F8) else Color.White,
        label = "bg"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                if (task.isCompleted) 1.dp else 6.dp,
                RoundedCornerShape(24.dp),
                spotColor = Color.Black.copy(alpha = if (task.isCompleted) 0.02f else 0.06f)
            )
            .clip(RoundedCornerShape(24.dp))
            .background(bgColor)
            .border(1.dp, if (task.isCompleted) Color(0xFFEEEEEE) else Color(0xFFF0F0F0), RoundedCornerShape(24.dp))
    ) {
        Row(Modifier.fillMaxWidth().padding(6.dp), verticalAlignment = Alignment.CenterVertically) {
            // Toggle
            IconButton(onClick = onToggle, Modifier.size(44.dp)) {
                Icon(
                    if (task.isCompleted) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                    "Toggle",
                    tint = if (task.isCompleted) Success else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp)
                )
            }

            Column(Modifier.weight(1f).padding(vertical = 10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        task.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (task.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                        textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(Modifier.width(8.dp))
                    Box(
                        Modifier.clip(RoundedCornerShape(6.dp)).background(priorityColor.copy(alpha = 0.1f))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Flag, null, Modifier.size(11.dp), tint = priorityColor)
                            Spacer(Modifier.width(2.dp))
                            Text(task.priority, style = MaterialTheme.typography.labelSmall, color = priorityColor, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                if (task.description.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(task.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                        textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null)
                }

                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CalendarMonth, null, Modifier.size(13.dp), tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(3.dp))
                    Text(task.dueDate, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Medium)
                    if (task.dueTime.isNotBlank()) {
                        Spacer(Modifier.width(10.dp))
                        Icon(Icons.Filled.AccessTime, null, Modifier.size(13.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.width(3.dp))
                        Text(task.dueTime, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            Column(Modifier.padding(end = 4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(
                    Modifier.size(34.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer).clickable(onClick = onEdit),
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Filled.Edit, "Edit", Modifier.size(15.dp), tint = MaterialTheme.colorScheme.primary) }
                Box(
                    Modifier.size(34.dp).clip(CircleShape).background(MaterialTheme.colorScheme.errorContainer).clickable(onClick = onDelete),
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Filled.Delete, "Delete", Modifier.size(15.dp), tint = MaterialTheme.colorScheme.error) }
            }
        }
    }
}
