package com.example.cia3.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Pending
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.cia3.ui.theme.Accent
import com.example.cia3.ui.theme.CardRed
import com.example.cia3.ui.theme.Primary
import com.example.cia3.ui.theme.PrimaryDark
import com.example.cia3.ui.theme.Success
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    totalCount: Int,
    completedCount: Int,
    pendingCount: Int,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val todayFormatted = SimpleDateFormat("EEEE, dd MMM yyyy", Locale.getDefault()).format(Date())
    val pct = if (totalCount > 0) completedCount * 100 / totalCount else 0

    Column(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        TopAppBar(
            title = { Text("Profile", fontWeight = FontWeight.Bold) },
            navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
        )

        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
            // ── Profile Card ──
            Box(
                Modifier.fillMaxWidth()
                    .shadow(8.dp, RoundedCornerShape(24.dp), spotColor = CardRed.copy(alpha = 0.15f))
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.horizontalGradient(listOf(CardRed, PrimaryDark)))
                    .padding(24.dp)
            ) {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier.size(72.dp).clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f))
                            .border(2.dp, Color.White.copy(alpha = 0.4f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Filled.Person, null, Modifier.size(40.dp), tint = Color.White) }

                    Spacer(Modifier.height(14.dp))
                    Text("Anirudh G - 2547111", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                    Spacer(Modifier.height(3.dp))
                    Text(todayFormatted, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.75f))

                    Spacer(Modifier.height(16.dp))

                    // Motivational message
                    val message = when {
                        totalCount == 0 -> "Start adding tasks to track your progress!"
                        pct >= 100 -> "🏆 Perfect score! Every task completed!"
                        pct >= 75 -> "🔥 Almost there! You're crushing it!"
                        pct >= 50 -> "💪 Halfway done! Keep the momentum!"
                        pct >= 25 -> "📈 Good start! Stay consistent!"
                        else -> "🚀 Let's get those tasks done!"
                    }
                    Box(
                        Modifier.clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.15f))
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(message, style = MaterialTheme.typography.bodySmall, color = Color.White, fontWeight = FontWeight.Medium)
                    }

                    Spacer(Modifier.height(14.dp))

                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.15f)).padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ProfileStat("Total", "$totalCount")
                        ProfileStat("Done", "$completedCount")
                        ProfileStat("Pending", "$pendingCount")
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // ── Stats ──
            Text("Statistics", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))

            ProfileInfoRow(Icons.Filled.TaskAlt, "Tasks Created", "$totalCount", Primary)
            ProfileInfoRow(Icons.Filled.CheckCircle, "Completed", "$completedCount", Success)
            ProfileInfoRow(Icons.Filled.Pending, "Pending", "$pendingCount", Accent)
            ProfileInfoRow(Icons.Filled.TrendingUp, "Completion Rate", "$pct%", if (pct >= 75) Success else if (pct >= 50) Accent else Primary)

            Spacer(Modifier.height(20.dp))

            // ── App Info ──
            Text("About", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))

            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                    .background(Color.White).border(1.dp, Color(0xFFF0F0F0), RoundedCornerShape(18.dp))
                    .padding(18.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(32.dp).clip(RoundedCornerShape(8.dp)).background(Primary.copy(alpha = 0.1f)), contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.EmojiEvents, null, Modifier.size(18.dp), tint = Primary)
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("Task Manager", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("Version 1.67", style = MaterialTheme.typography.labelSmall, color = Color(0xFF999999))
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("Built with Lovely Claude Opus, Kotlin, Jetpack Compose, Room Database, and MVVM Architecture.", style = MaterialTheme.typography.bodySmall, color = Color(0xFF777777))
                }
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun ProfileStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Color.White)
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.65f))
    }
}

@Composable
private fun ProfileInfoRow(icon: ImageVector, label: String, value: String, color: Color) {
    Box(
        Modifier.fillMaxWidth().padding(vertical = 3.dp)
            .clip(RoundedCornerShape(14.dp)).background(Color.White)
            .border(1.dp, Color(0xFFF0F0F0), RoundedCornerShape(14.dp))
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(color.copy(alpha = 0.08f)), contentAlignment = Alignment.Center) {
                Icon(icon, null, Modifier.size(18.dp), tint = color)
            }
            Spacer(Modifier.width(12.dp))
            Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = color)
        }
    }
}

