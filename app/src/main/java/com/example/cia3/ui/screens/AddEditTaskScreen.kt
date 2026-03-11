package com.example.cia3.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Title
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.cia3.data.Task
import com.example.cia3.ui.theme.CardRed
import com.example.cia3.ui.theme.PrimaryDark
import com.example.cia3.ui.theme.PriorityHigh
import com.example.cia3.ui.theme.PriorityLow
import com.example.cia3.ui.theme.PriorityMedium
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditTaskScreen(
    existingTask: Task?,
    onSave: (Task) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var dueDate by remember { mutableStateOf("") }
    var dueTime by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf("Medium") }
    var titleError by remember { mutableStateOf(false) }
    var dueDateError by remember { mutableStateOf(false) }
    var initialized by remember { mutableStateOf(false) }

    val isEditing = existingTask != null

    LaunchedEffect(existingTask) {
        if (existingTask != null && !initialized) {
            title = existingTask.title
            description = existingTask.description
            dueDate = existingTask.dueDate
            dueTime = existingTask.dueTime
            priority = existingTask.priority
            initialized = true
        }
    }

    val context = LocalContext.current
    val calendar = Calendar.getInstance()

    val datePickerDialog = remember {
        DatePickerDialog(context, { _, y, m, d ->
            dueDate = "%04d-%02d-%02d".format(y, m + 1, d); dueDateError = false
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).apply {
            datePicker.minDate = System.currentTimeMillis() - 1000
        }
    }

    val timePickerDialog = remember {
        TimePickerDialog(context, { _, h, m ->
            val ap = if (h < 12) "AM" else "PM"
            val hr = if (h == 0) 12 else if (h > 12) h - 12 else h
            dueTime = "%d:%02d %s".format(hr, m, ap)
        }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), false)
    }

    Column(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        TopAppBar(
            title = { Text(if (isEditing) "Edit Task" else "New Task", fontWeight = FontWeight.Bold) },
            navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
        )

        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)
        ) {
            // ── Banner ──
            Box(
                Modifier.fillMaxWidth()
                    .shadow(8.dp, RoundedCornerShape(24.dp), spotColor = CardRed.copy(alpha = 0.2f))
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.horizontalGradient(listOf(CardRed, PrimaryDark)))
                    .padding(22.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(44.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.2f)), contentAlignment = Alignment.Center) {
                        Icon(if (isEditing) Icons.Outlined.Edit else Icons.Outlined.Add, null, tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(if (isEditing) "Update Your Task" else "Create Something Great", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                        Spacer(Modifier.height(2.dp))
                        Text(if (isEditing) "Modify the details below" else "Fill in details to stay on track", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(0.8f))
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // ── Title ──
            SectionLabel("Task Title")
            OutlinedTextField(
                value = title, onValueChange = { title = it; titleError = false },
                placeholder = { Text("What needs to be done?") },
                leadingIcon = { Icon(Icons.Filled.Title, null, tint = if (titleError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary) },
                isError = titleError,
                supportingText = { if (titleError) Text("Please enter a title") },
                modifier = Modifier.fillMaxWidth().animateContentSize(),
                shape = RoundedCornerShape(16.dp),
                colors = fieldColors(),
                singleLine = true
            )

            Spacer(Modifier.height(10.dp))

            // ── Description ──
            SectionLabel("Description (optional)")
            OutlinedTextField(
                value = description, onValueChange = { description = it },
                placeholder = { Text("Add more details...") },
                leadingIcon = { Icon(Icons.Filled.Description, null, tint = MaterialTheme.colorScheme.primary) },
                modifier = Modifier.fillMaxWidth().height(120.dp),
                shape = RoundedCornerShape(16.dp),
                colors = fieldColors(),
                maxLines = 4
            )

            Spacer(Modifier.height(10.dp))

            // ── Date & Time ──
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(Modifier.weight(1f)) {
                    SectionLabel("Due Date *")
                    PickerBox(
                        text = if (dueDate.isBlank()) "Pick date" else formatDateDisplay(dueDate),
                        icon = Icons.Filled.CalendarMonth,
                        iconTint = CardRed,
                        isError = dueDateError, isEmpty = dueDate.isBlank(),
                        onClick = { datePickerDialog.show() }
                    )
                    if (dueDateError) Text("Required", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(start = 16.dp, top = 3.dp))
                }
                Column(Modifier.weight(1f)) {
                    SectionLabel("Time")
                    PickerBox(
                        text = dueTime.ifBlank { "Pick time" },
                        icon = Icons.Filled.AccessTime,
                        iconTint = MaterialTheme.colorScheme.tertiary,
                        isError = false, isEmpty = dueTime.isBlank(),
                        onClick = { timePickerDialog.show() }
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // ── Priority ──
            SectionLabel("Priority")
            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PriorityChip("Low", PriorityLow, priority == "Low", Modifier.weight(1f)) { priority = "Low" }
                PriorityChip("Medium", PriorityMedium, priority == "Medium", Modifier.weight(1f)) { priority = "Medium" }
                PriorityChip("High", PriorityHigh, priority == "High", Modifier.weight(1f)) { priority = "High" }
            }

            Spacer(Modifier.height(28.dp))

            // ── Save ──
            Button(
                onClick = {
                    titleError = title.isBlank(); dueDateError = dueDate.isBlank()
                    if (!titleError && !dueDateError) {
                        val task = if (isEditing) existingTask!!.copy(title = title.trim(), description = description.trim(), dueDate = dueDate.trim(), dueTime = dueTime.trim(), priority = priority)
                        else Task(title = title.trim(), description = description.trim(), dueDate = dueDate.trim(), dueTime = dueTime.trim(), priority = priority)
                        onSave(task)
                    }
                },
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                elevation = ButtonDefaults.buttonElevation(6.dp)
            ) {
                Icon(Icons.Filled.Save, null, Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (isEditing) "Update Task" else "Create Task", fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(36.dp))
        }
    }
}

// Format "2025-03-11" → "Mar 11, 2025"
private fun formatDateDisplay(date: String): String {
    return try {
        val parts = date.split("-")
        val months = listOf("", "Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
        val m = parts[1].toInt()
        "${months[m]} ${parts[2].toInt()}, ${parts[0]}"
    } catch (_: Exception) { date }
}

@Composable
private fun PickerBox(text: String, icon: androidx.compose.ui.graphics.vector.ImageVector, iconTint: Color, isError: Boolean, isEmpty: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.fillMaxWidth()
            .shadow(1.dp, RoundedCornerShape(14.dp), spotColor = Color.Black.copy(alpha = 0.02f))
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White).border(1.dp, if (isError) MaterialTheme.colorScheme.error else Color(0xFFEEEEEE), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick).padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, Modifier.size(18.dp), tint = iconTint)
            Spacer(Modifier.width(8.dp))
            Text(text, style = MaterialTheme.typography.bodyMedium, color = if (isEmpty) Color(0xFFBBBBBB) else MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(bottom = 5.dp))
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = MaterialTheme.colorScheme.primary,
    unfocusedBorderColor = Color(0xFFEEEEEE),
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White
)

@Composable
private fun PriorityChip(label: String, color: Color, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .shadow(if (selected) 3.dp else 0.dp, RoundedCornerShape(50.dp), spotColor = color.copy(alpha = 0.25f))
            .clip(RoundedCornerShape(50.dp))
            .background(if (selected) color.copy(alpha = 0.12f) else Color.White)
            .border(if (selected) 2.dp else 1.dp, if (selected) color else Color(0xFFE8E8E8), RoundedCornerShape(50.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Flag, null, Modifier.size(14.dp), tint = if (selected) color else Color(0xFFBBBBBB))
            Spacer(Modifier.width(4.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal, color = if (selected) color else Color(0xFF999999))
        }
    }
}
