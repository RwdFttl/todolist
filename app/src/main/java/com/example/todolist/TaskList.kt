package com.example.todolist
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun TaskList(
    tasks: List<Task>,
    viewModel: TodoViewModel,
    emptyMessage: String,
    isDeleting: Boolean = false
) {
    if (tasks.isEmpty()) {
        Text(
            text = emptyMessage,
            modifier = Modifier.padding(
                top = 100.dp,
                start = 16.dp
            )
        )
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 100.dp, start = 16.dp, end = 16.dp)

        ) {
            items(tasks, key = { it.id }) { task ->
                TaskItem(
                    task = task,
                    viewModel = viewModel,
                    isDeleting = isDeleting
                )
            }
        }
    }
}