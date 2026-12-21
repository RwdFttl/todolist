package com.example.todolist

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.flow.Flow

fun getCurrentTime(): String {
    return SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault()).format(Date())
}

enum class TaskStatus(val label: String) {
    PENDING("Pending"),
    IN_PROGRESS("In Progress"),
    DONE("Done")
}
class TodoViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = TodoDatabase.getInstance(application).taskDao()

    var taskList by mutableStateOf(listOf<Task>())
        private set


    val pendingTasks: Flow<List<Task>> = dao.getPendingTasks()
    val inProgressTasks: Flow<List<Task>> = dao.getInProgressTasks()
    val doneTasks: Flow<List<Task>> = dao.getDoneTasks()

    var selectedTab by mutableIntStateOf(0)
    fun changeSelectedTab(index: Int) {
        selectedTab = index
    }
    var selectedTaskIds = mutableStateListOf<String>()

    fun addTask(label: String, description: String, status: TaskStatus) {
        if (label.isNotBlank()) {
            val newTask = Task(
                id = UUID.randomUUID().toString(),
                label = label,
                description = description,
                createdAt = getCurrentTime(),
                status = status
            )
            viewModelScope.launch {
                dao.insertTask(newTask)
            }
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            dao.deleteTask(task)
        }
    }

    fun deleteSelectedTasks(ids: List<String>) {
        viewModelScope.launch {
            dao.deleteSelectedTasks(ids)
            selectedTaskIds.clear()
        }
    }

    fun editTask(oldTask: Task, newLabel: String, newDescription: String, newStatus: TaskStatus) {
        if (newLabel.isNotBlank()) {
            val updated = oldTask.copy(
                label = newLabel,
                description = newDescription,
                editedAt = getCurrentTime(),
                status = newStatus
            )
            viewModelScope.launch {
                dao.updateTask(updated)
            }
        }
    }
}
