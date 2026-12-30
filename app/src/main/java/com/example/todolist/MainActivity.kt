package com.example.todolist

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.todolist.ui.theme.TodolistTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Icon
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavController
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts




class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TodolistTheme {
                val navController = rememberNavController()
                val viewModel: TodoViewModel = viewModel()

                NavHost(navController = navController, startDestination = "tasks") {
                    composable("tasks") {
                        ToDoApp(
                            viewModel = viewModel,
                            onNavigateToDelete = { navController.navigateSingleTop("delete_tasks") }
                        )
                    }
                    composable("delete_tasks") {
                        DeleteTasksScreen(
                            viewModel = viewModel,
                            onNavigateBack = { navController.navigateSingleTop("tasks") },
                        )
                    }
                }
            }
        }
    }
}

fun NavController.navigateSingleTop(route: String) {
    if (currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED) {
        navigate(route)
    }
}

@Composable
fun ToDoApp(viewModel: TodoViewModel, onNavigateToDelete: () -> Unit) {
    val selectedTab = viewModel.selectedTab
    var isAdding by remember { mutableStateOf(false) }
    var taskLabel by remember { mutableStateOf("") }
    var taskDescription by remember { mutableStateOf("") }
    var taskStatus by remember { mutableStateOf(TaskStatus.PENDING) }
    val context = LocalContext.current
    val notificationHelper = remember { NotificationHelper(context) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            if (isGranted) {
                notificationHelper.scheduleDailyReminder()
            }
        }
    )

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            notificationHelper.scheduleDailyReminder()
        }
    }


    val pendingTasks by viewModel.pendingTasks.collectAsState(
        initial = emptyList()
    )
    val inProgressTasks by viewModel.inProgressTasks.collectAsState(
        initial = emptyList()
    )
    val doneTasks by viewModel.doneTasks.collectAsState(
        initial = emptyList()
    )

    val tabs = listOf(
        "Pending",
        "In Progress",
        "Done"
    )

    TabRow(selectedTabIndex = selectedTab, Modifier.padding(top = 32.dp)) {
        tabs.forEachIndexed { index, title ->
            Tab(
                selected = selectedTab == index,
                onClick = { viewModel.changeSelectedTab(index)},
                text = { Text(title) }
            )
        }
    }

    when (selectedTab) {

        0 -> TaskList(
            tasks = pendingTasks,
            viewModel = viewModel,
            emptyMessage = "No pending tasks. Press + to add a task!",
        )

        1 -> TaskList(
            tasks = inProgressTasks,
            viewModel = viewModel,
            emptyMessage = "No tasks in progress.",
        )

        2 -> TaskList(
            tasks = doneTasks,
            viewModel = viewModel,
            emptyMessage = "No completed tasks yet.",
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .padding(24.dp)
    ) {
        Button(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(48.dp),
            shape = RoundedCornerShape(16.dp),
            contentPadding = PaddingValues(0.dp),
            onClick = {
                isAdding = true
            }
        ) {
            Text("+")
        }
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .padding(24.dp)
    ) {
        Button(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .size(48.dp),
            shape = RoundedCornerShape(16.dp),
            contentPadding = PaddingValues(0.dp),
            onClick = {
                if (pendingTasks.isNotEmpty() || inProgressTasks.isNotEmpty() || doneTasks.isNotEmpty()) {
                    onNavigateToDelete()
                }
                else {
                    Toast.makeText(context, "No tasks to delete", Toast.LENGTH_SHORT).show()
                }
            }
        ) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "Delete Tasks"
            )
        }
    }

    if (isAdding) {
        var expanded by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = {
                isAdding = false
                taskLabel = ""
                taskDescription = ""
                taskStatus = TaskStatus.PENDING
            },
            title = { Text("Add Task") },
            text = {
                Column {
                    TextField(
                        value = taskLabel,
                        onValueChange = { newTask -> taskLabel = newTask },
                        label = { Text("Label") },
                        singleLine = true
                    )
                    TextField(
                        value = taskDescription,
                        onValueChange = { newTask -> taskDescription = newTask },
                        label = { Text("Description") },
                    )
                    Box(modifier = Modifier.padding(16.dp)) {
                        OutlinedButton(
                            onClick = { expanded = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(text = "Status: ${taskStatus.label}")
                        }
                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            TaskStatus.entries.forEach { status ->
                                DropdownMenuItem(
                                    text = { Text(status.label) },
                                    onClick = {
                                        taskStatus = status
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Button(
                        modifier = Modifier.width(100.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Gray),
                        onClick = { isAdding = false }
                    ) {
                        Text("Cancel")
                    }
                    Button(
                        modifier = Modifier.width(100.dp),
                        onClick = {
                            if (taskLabel.isNotBlank()) {
                                viewModel.addTask(taskLabel, taskDescription, taskStatus)
                                isAdding = false
                                taskLabel = ""
                                taskDescription = ""
                                taskStatus = TaskStatus.PENDING
                            }
                        }
                    ) {
                        Text("Save")
                    }
                }
            }
        )
    }
}