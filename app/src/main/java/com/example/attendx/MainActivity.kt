package com.example.attendx

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.attendx.ui.theme.AttendXTheme
import kotlinx.coroutines.launch

data class Subject(
    val name: String,
    val attended: Int,
    val total: Int
) {
    val percentage: Float
        get() = if (total == 0) 0f else attended * 100f / total

    // Kitni class miss kar sakte ho, 75% se neeche gire bina
    val classesCanMiss: Int
        get() {
            if (percentage < 75f) return 0
            return ((attended - 0.75f * total) / 0.75f).toInt()
        }

    // 75% tak pahunchne ke liye lagatar kitni class attend karni padegi
    val classesNeeded: Int
        get() {
            if (percentage >= 75f) return 0
            return kotlin.math.ceil((0.75f * total - attended) / 0.25f).toInt()
        }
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
    val context = LocalContext.current
    val subjects = remember {
        mutableStateListOf<Subject>().apply {
            val saved = loadSubjects(context)
            if (saved == null) {
                addAll(defaultSubjects())
            } else {
                addAll(saved)
                // Ek baar ke liye jo subject kam hain wo jod do, taaki purana
                // save data hone par bhi saare subject dikh jayein
                if (!isSeeded(context)) {
                    val existingNames = map { it.name }
                    addAll(defaultSubjects().filter { it.name !in existingNames })
                    saveSubjects(context, this)
                    markSeeded(context)
                }
            }
        }
    }
    var showAddDialog by remember { mutableStateOf(false) }
    var subjectToDelete by remember { mutableStateOf<Int?>(null) }
    var subjectToEdit by remember { mutableStateOf<Int?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AttendX", fontWeight = FontWeight.Bold) }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Text("+", fontSize = 24.sp)
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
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
            if (subjects.isNotEmpty()) {
                item {
                    val totalAttended = subjects.sumOf { it.attended }
                    val totalClasses = subjects.sumOf { it.total }
                    val overall = if (totalClasses == 0) 0f
                    else totalAttended * 100f / totalClasses
                    val overallSafe = overall >= 75f
                    val overallColor =
                        if (overallSafe) Color(0xFF2E7D32) else Color(0xFFC62828)
                    val dangerCount = subjects.count { it.percentage < 75f }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    "Overall Attendance",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    "${overall.toInt()}%",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = overallColor
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                "Attended $totalAttended / $totalClasses classes in ${subjects.size} " +
                                        if (subjects.size == 1) "subject" else "subjects",
                                color = Color.Gray,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = { overall / 100f },
                                modifier = Modifier.fillMaxWidth(),
                                color = overallColor,
                                drawStopIndicator = {}
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                when {
                                    dangerCount == 0 ->
                                        "All subjects are at or above 75%"
                                    dangerCount == 1 ->
                                        "1 subject is below 75%"
                                    else ->
                                        "$dangerCount subjects are below 75%"
                                },
                                color = if (dangerCount == 0)
                                    Color(0xFF2E7D32) else Color(0xFFC62828),
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
            if (subjects.isEmpty()) {
                item {
                    Text(
                        "No subjects yet. Tap + to add your first subject.",
                        color = Color.Gray,
                        fontSize = 15.sp
                    )
                }
            }
            itemsIndexed(subjects) { index, subject ->
                SubjectCard(
                    subject = subject,
                    onPresent = {
                        val previous = subject
                        subjects[index] = subject.copy(
                            attended = subject.attended + 1,
                            total = subject.total + 1
                        )
                        saveSubjects(context, subjects)
                        scope.launch {
                            val result = snackbarHostState.showSnackbar(
                                message = "Marked Present in ${subject.name}",
                                actionLabel = "UNDO",
                                duration = SnackbarDuration.Short
                            )
                            if (result == SnackbarResult.ActionPerformed &&
                                index < subjects.size
                            ) {
                                subjects[index] = previous
                                saveSubjects(context, subjects)
                            }
                        }
                    },
                    onAbsent = {
                        val previous = subject
                        subjects[index] = subject.copy(
                            total = subject.total + 1
                        )
                        saveSubjects(context, subjects)
                        scope.launch {
                            val result = snackbarHostState.showSnackbar(
                                message = "Marked Absent in ${subject.name}",
                                actionLabel = "UNDO",
                                duration = SnackbarDuration.Short
                            )
                            if (result == SnackbarResult.ActionPerformed &&
                                index < subjects.size
                            ) {
                                subjects[index] = previous
                                saveSubjects(context, subjects)
                            }
                        }
                    },
                    onEdit = { subjectToEdit = index },
                    onDelete = { subjectToDelete = index }
                )
            }
        }
    }

    if (showAddDialog) {
        SubjectDialog(
            title = "Add Subject",
            initial = null,
            onDismiss = { showAddDialog = false },
            onSave = { subject ->
                subjects.add(subject)
                saveSubjects(context, subjects)
                showAddDialog = false
            }
        )
    }

    subjectToEdit?.let { index ->
        SubjectDialog(
            title = "Edit Subject",
            initial = subjects[index],
            onDismiss = { subjectToEdit = null },
            onSave = { subject ->
                subjects[index] = subject
                saveSubjects(context, subjects)
                subjectToEdit = null
            }
        )
    }

    subjectToDelete?.let { index ->
        AlertDialog(
            onDismissRequest = { subjectToDelete = null },
            title = { Text("Delete Subject") },
            text = {
                Text("Are you sure you want to delete ${subjects[index].name}?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        subjects.removeAt(index)
                        saveSubjects(context, subjects)
                        subjectToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFC62828)
                    )
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { subjectToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun SubjectDialog(
    title: String,
    initial: Subject?,
    onDismiss: () -> Unit,
    onSave: (Subject) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var attended by remember { mutableStateOf(initial?.attended?.toString() ?: "") }
    var total by remember { mutableStateOf(initial?.total?.toString() ?: "") }
    var error by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Subject Name") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = attended,
                    onValueChange = { attended = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Classes Attended") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(
                    value = total,
                    onValueChange = { total = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Total Classes") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                if (error.isNotEmpty()) {
                    Text(error, color = Color(0xFFC62828), fontSize = 13.sp)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val attendedCount = attended.toIntOrNull()
                val totalCount = total.toIntOrNull()
                when {
                    name.isBlank() -> error = "Please enter the subject name"
                    attendedCount == null || totalCount == null ->
                        error = "Please enter valid numbers"
                    totalCount == 0 -> error = "Total classes cannot be zero"
                    attendedCount > totalCount ->
                        error = "Attended classes cannot be more than total classes"
                    else -> onSave(Subject(name.trim(), attendedCount, totalCount))
                }
            }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun SubjectCard(
    subject: Subject,
    onPresent: () -> Unit,
    onAbsent: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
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
                color = statusColor,
                drawStopIndicator = {}
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                if (isSafe) "Safe, keep it up" else "Danger! Do not miss the next classes",
                color = statusColor,
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                when {
                    !isSafe ->
                        "Attend the next ${subject.classesNeeded} classes to reach 75%"
                    subject.classesCanMiss > 0 ->
                        "You can miss ${subject.classesCanMiss} more classes"
                    else ->
                        "Do not miss the next class"
                },
                color = Color.Gray,
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onPresent,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF2E7D32)
                    )
                ) {
                    Text("Present")
                }
                OutlinedButton(
                    onClick = onAbsent,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Absent", color = Color(0xFFC62828))
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onEdit) {
                    Text("Edit", fontSize = 13.sp)
                }
                TextButton(onClick = onDelete) {
                    Text("Delete", color = Color(0xFFC62828), fontSize = 13.sp)
                }
            }
        }
    }
}

fun defaultSubjects(): List<Subject> = listOf(
    Subject("CSEC701", 15, 20),
    Subject("Data Structures", 18, 22),
    Subject("Operating System", 14, 20),
    Subject("DBMS", 20, 24),
    Subject("Computer Networks", 11, 18)
)

fun isSeeded(context: Context): Boolean =
    context.getSharedPreferences("attendx", Context.MODE_PRIVATE)
        .getBoolean("seeded_v3", false)

fun markSeeded(context: Context) {
    context.getSharedPreferences("attendx", Context.MODE_PRIVATE)
        .edit()
        .putBoolean("seeded_v3", true)
        .apply()
}

fun saveSubjects(context: Context, subjects: List<Subject>) {
    val data = subjects.joinToString(";") {
        "${it.name}|${it.attended}|${it.total}"
    }
    context.getSharedPreferences("attendx", Context.MODE_PRIVATE)
        .edit()
        .putString("subjects", data)
        .apply()
}

fun loadSubjects(context: Context): List<Subject>? {
    val data = context.getSharedPreferences("attendx", Context.MODE_PRIVATE)
        .getString("subjects", null) ?: return null
    if (data.isEmpty()) return emptyList()
    return data.split(";").mapNotNull { entry ->
        val parts = entry.split("|")
        if (parts.size != 3) null
        else Subject(
            name = parts[0],
            attended = parts[1].toIntOrNull() ?: return@mapNotNull null,
            total = parts[2].toIntOrNull() ?: return@mapNotNull null
        )
    }
}
