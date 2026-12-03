package com.example.todolist

import androidx.compose.foundation.lazy.items
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.todolist.ui.theme.TodolistTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.runtime.getValue
import androidx.compose.ui.draw.rotate
import androidx.compose.foundation.combinedClickable
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import java.util.UUID
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import android.content.Context
import com.google.gson.Gson
import androidx.core.content.edit
import com.google.gson.reflect.TypeToken

data class Task(
    val id: String = UUID.randomUUID().toString(),
    val label: String,
    val description: String = "",
    val isDone: Boolean = false,
    val createdAt: String = getCurrentTime(),
    val editedAt: String? = null
)

class TodoViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("todo_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()
    private fun saveTasks() {
        val json = gson.toJson(taskList)
        prefs.edit { putString("tasks", json) }
    }
    private fun loadTasks() {
        val savedTasks = prefs.getString("tasks", null)
        if (savedTasks != null) {
            taskList = gson.fromJson(savedTasks,object: TypeToken<List<Task>>() {}.type)
        }
    }
    var taskList by mutableStateOf(listOf<Task>())
        private set

    init { loadTasks() }

    fun addTask(label: String, description: String) {
        if (label.isNotBlank()) {
            taskList = taskList + Task(label = label, description = description)
            saveTasks()
        }
    }

    fun deleteTask(task: Task) {
        taskList = taskList - task
        saveTasks()
    }

    fun editTask(oldTask: Task, newLabel: String, newDescription: String) {
        if (newLabel.isNotBlank()) {
            taskList = taskList.map { currentTask ->
                if (currentTask == oldTask) {
                    currentTask.copy(
                        label = newLabel,
                        description = newDescription,
                        editedAt = getCurrentTime()
                    )
                } else {
                    currentTask
                }
            }
            saveTasks()
        }
    }

    fun toggleDone(oldTask: Task, isDone: Boolean ) {
        taskList = taskList.map { currentTask ->
            if (currentTask == oldTask) {
                currentTask.copy(
                    isDone = isDone
                )
            } else {
                currentTask
            }
        }
        saveTasks()
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TodolistTheme {
                ToDoApp()
            }
        }
    }
}
fun getCurrentTime(): String {
    return SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault()).format(Date())
}

@Composable
fun ToDoApp(viewModel: TodoViewModel = viewModel()) {
    var isAdding by remember {mutableStateOf(false)}
    var taskLabel by remember {mutableStateOf("")}
    var taskDescription by remember {mutableStateOf("")}

    if (viewModel.taskList.isEmpty()) {Text(modifier = Modifier.padding(top = 48.dp, start = 16.dp), text = "Press + to add new tasks, hold an existing task to edit or delete it")}
    LazyColumn(modifier = Modifier
        .fillMaxWidth()
        .padding(start = 16.dp, top = 48.dp, end = 16.dp)
        .heightIn(min = 48.dp),contentPadding = PaddingValues(bottom = 100.dp)) {
        items(viewModel.taskList, key = { it.id }) { task ->
            var expanded by remember {mutableStateOf(false)}
            var onEditMode by remember {mutableStateOf(false)}
            var editedTaskLabel by remember {mutableStateOf("")}
            var editedTaskDescription by remember {mutableStateOf("")}
            val rotationAngle by animateFloatAsState(
                targetValue = if (expanded) 180f else 0f,
                label = "ArrowRotation"
            )
            val timeStampLabel = if (task.editedAt != null) {
                "Edited ${task.editedAt}"
            } else {
                "Added ${task.createdAt}"
            }
            Column(modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFF2F2F2), RoundedCornerShape(12.dp))
                .padding(4.dp)
                .combinedClickable(
                    onClick = {
                        if (task.description.isNotBlank()) {
                            expanded = !expanded
                        }
                    },
                    onLongClick = {
                        onEditMode = true
                        editedTaskLabel = task.label
                        editedTaskDescription = task.description
                    }
                )) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = task.isDone,
                        onCheckedChange = { checked ->
                            viewModel.toggleDone(task, checked)
                        }
                    )
                    Text(text = task.label,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    if (task.description.isNotBlank()) {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = if (expanded) "Collapse" else "Expand",
                            modifier = Modifier
                                .padding(end = 16.dp)
                                .rotate(rotationAngle)
                        )
                    } else {
                        Text(
                            modifier = Modifier.padding(end = 12.dp),
                            text = timeStampLabel,
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                }
                if (expanded) {
                    Text(text = task.description,
                        Modifier.padding(start = 48.dp, bottom = 4.dp)
                    )
                    Text(
                        modifier = Modifier
                            .align(Alignment.End)
                            .padding(end = 12.dp),
                        text = timeStampLabel,
                        fontSize = 12.sp,
                        color = Color.Gray
                    )

                }
            }
            Spacer(modifier = Modifier.height(8.dp))

            if (onEditMode) {
                AlertDialog(
                    onDismissRequest = {onEditMode = false;editedTaskLabel = "";editedTaskDescription = ""},
                    title = {Text("Edit Task")},
                    text = {
                        Column {
                            TextField(
                                value = editedTaskLabel,
                                onValueChange = { newTask -> editedTaskLabel = newTask },
                                label = { Text("Label") },
                                singleLine = true
                            )
                            TextField(
                                value = editedTaskDescription,
                                onValueChange = { newTask -> editedTaskDescription = newTask },
                                label = { Text("Description") },
                            )}},
                    confirmButton = {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Button(
                                modifier = Modifier.width(100.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)
                                ),
                                onClick = {viewModel.deleteTask(task)
                                    onEditMode = false
                                    editedTaskLabel = ""
                                    editedTaskDescription = ""}
                            ) {
                                Text("Delete")
                            }
                            Button(
                                modifier = Modifier.width(100.dp),
                                onClick = {viewModel.editTask(task, editedTaskLabel,editedTaskDescription)
                                        onEditMode = false
                                        editedTaskLabel = ""
                                        editedTaskDescription = ""

                                }
                            ) {
                                Text("Save")
                            }

                        }
                    }
                )
            }

        }
    }

    Box(modifier = Modifier
        .fillMaxSize()
        .navigationBarsPadding()
        .padding(24.dp)) {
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

    if (isAdding) {
        AlertDialog(
            onDismissRequest = {isAdding = false; taskLabel = ""; taskDescription = "";},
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
                    )}},
            confirmButton = {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Button(
                        modifier = Modifier.width(100.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Gray),
                        onClick = {isAdding = false}
                    ) {
                        Text("Cancel")
                    }
                    Button(
                        modifier = Modifier.width(100.dp),
                        onClick =  {
                            if (taskLabel.isNotBlank()) {
                                viewModel.addTask(taskLabel,taskDescription)
                                isAdding = false
                                taskLabel = ""
                                taskDescription = ""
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

