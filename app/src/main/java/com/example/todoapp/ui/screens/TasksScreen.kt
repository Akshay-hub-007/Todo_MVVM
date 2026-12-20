package com.example.todoapp.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.todoapp.data.room_database.TaskItem
import com.example.todoapp.viewmodel.TaskViewModel

@Composable
fun TodoListScreen(viewModel: TaskViewModel) {

    val tasks by viewModel.allTasks.collectAsState()

    var taskToEdit by remember { mutableStateOf<TaskItem?>(null) }
    var showEditorDialog by remember { mutableStateOf(false) }

    val doneCount = tasks.count { it.isDone }
    val remaining = tasks.size - doneCount

    Scaffold(
        containerColor = AppColors.Background,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    taskToEdit = null
                    showEditorDialog = true
                },
                shape = RoundedCornerShape(20.dp),
                containerColor = AppColors.Primary,
                contentColor = Color.White,
                elevation = FloatingActionButtonDefaults.elevation(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add new task"
                )
                Text(
                    text = "New Task",
                    modifier = Modifier.padding(start = 8.dp),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
        ) {

            Text(
                text = "My Tasks",
                modifier = Modifier.padding(top = 28.dp),
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                color = AppColors.Ink
            )
            Text(
                text = "Stay on top of your day",
                color = AppColors.Muted,
                fontSize = 14.sp
            )

            Spacer(Modifier.height(20.dp))

            ProgressCard(
                total = tasks.size,
                done = doneCount,
                remaining = remaining
            )

            Spacer(Modifier.height(24.dp))

            Text(
                text = "Tasks",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = AppColors.Ink
            )

            Spacer(Modifier.height(12.dp))

            if (tasks.isEmpty()) {
                EmptyState()
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 96.dp)
                ) {
                    items(items = tasks, key = { it.id }) { task ->
                        TodoItem(
                            item = task,
                            onEditClick = {
                                taskToEdit = task
                                showEditorDialog = true
                            },
                            onDeleteClick = { viewModel.deleteTask(task) },
                            onCheckChange = { checked ->
                                viewModel.updateTask(task.copy(isDone = checked))
                            }
                        )
                    }
                }
            }
        }
    }

    if (showEditorDialog) {
        TaskEdtorDialog(
            task = taskToEdit,
            onSave = { newName ->
                val current = taskToEdit
                if (current == null) {
                    viewModel.addTask(TaskItem(taskName = newName, isDone = false))
                } else {
                    viewModel.updateTask(current.copy(taskName = newName))
                }
                showEditorDialog = false
                taskToEdit = null
            },
            onCancel = {
                showEditorDialog = false
                taskToEdit = null
            }
        )
    }
}

@Composable
private fun ProgressCard(total: Int, done: Int, remaining: Int) {
    val progress by animateFloatAsState(
        targetValue = if (total == 0) 0f else done.toFloat() / total,
        label = "progress"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.linearGradient(listOf(AppColors.Primary, AppColors.PrimaryLight))
            )
            .padding(22.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (remaining == 0 && total > 0) "All done! 🎉"
                        else "$remaining remaining today",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "$done of $total completed",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 14.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.White
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50)),
                color = Color.White,
                trackColor = Color.White.copy(alpha = 0.25f)
            )
        }
    }
}

@Composable
private fun EmptyState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(88.dp)
                .clip(CircleShape)
                .background(AppColors.PrimarySoft),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "📝", fontSize = 40.sp)
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = "No tasks yet",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = AppColors.Ink
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Tap \"New Task\" to add your first one.",
            color = AppColors.Muted,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )
    }
}