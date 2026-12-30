package com.example.attendx

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.attendx.ui.theme.AttendXTheme

data class Subject(
    val name: String,
    val attended: Int,
    val total: Int
) {
    val percentage: Float
        get() = if (total == 0) 0f else attended * 100f / total
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AttendXTheme {
                AttendXApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendXApp() {
    val subjects = listOf(
        Subject("Data Structures", 18, 22),
        Subject("Operating System", 14, 20),
        Subject("DBMS", 20, 24),
        Subject("Computer Networks", 11, 18)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AttendX", fontWeight = FontWeight.Bold) }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { /* TODO: Add Subject */ }) {
                Text("+", fontSize = 24.sp)
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    "My Subjects",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Subjects below 75% are in danger",
                    color = Color.Gray,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
            items(subjects) { subject ->
                SubjectCard(subject)
            }
        }
    }
}

@Composable
fun SubjectCard(subject: Subject) {
    val isSafe = subject.percentage >= 75f
    val statusColor = if (isSafe) Color(0xFF2E7D32) else Color(0xFFC62828)

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(subject.name, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    "${subject.percentage.toInt()}%",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = statusColor
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                "Attended ${subject.attended} / ${subject.total} classes",
                color = Color.Gray,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { subject.percentage / 100f },
                modifier = Modifier.fillMaxWidth(),
                color = statusColor
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                if (isSafe) "Safe, keep it up" else "Danger! Do not miss the next classes",
                color = statusColor,
                fontSize = 13.sp
            )
        }
    }
}