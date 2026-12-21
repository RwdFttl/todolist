package com.example.todolist


import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.ButtonDefaults
import androidx.compose.ui.graphics.Color

@Composable
fun DeleteTasksScreen(viewModel: TodoViewModel,onNavigateBack: () -> Unit) {


    val selectedTaskIds = viewModel.selectedTaskIds

    val selectedTab = viewModel.selectedTab

    val pendingTasks by viewModel.pendingTasks.collectAsState(
        initial = emptyList()
    )
    val inProgressTasks by viewModel.inProgressTasks.collectAsState(
        initial = emptyList()
    )
    val doneTasks by viewModel.doneTasks.collectAsState(
        initial = emptyList()
    )

    val currentTasks = when (selectedTab) {
        0 -> pendingTasks
        1 -> inProgressTasks
        else -> doneTasks
    }
    val currentTaskIds = currentTasks.map { it.id }
    val allSelected = currentTaskIds.isNotEmpty() && currentTaskIds.all { it in selectedTaskIds }

    val tabs = listOf(
        "Pending",
        "In Progress",
        "Done"
    )

    TabRow(selectedTabIndex = selectedTab, Modifier.padding(top = 24.dp)) {
        tabs.forEachIndexed { index, title ->
            Tab(
                selected = selectedTab == index,
                onClick = { viewModel.changeSelectedTab(index) },
                text = { Text(title) }
            )
        }
    }

    when (selectedTab) {

        0 -> TaskList(
            tasks = pendingTasks,
            viewModel = viewModel,
            emptyMessage = "No pending tasks. Press + to add a task!",
            isDeleting = true
        )

        1 -> TaskList(
            tasks = inProgressTasks,
            viewModel = viewModel,
            emptyMessage = "No tasks in progress.",
            isDeleting = true

        )

        2 -> TaskList(
            tasks = doneTasks,
            viewModel = viewModel,
            emptyMessage = "No completed tasks yet.",
            isDeleting = true

        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
    ) {
        if (selectedTaskIds.isNotEmpty()) {
            Button(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(24.dp),
                onClick = {
                    viewModel.deleteSelectedTasks(selectedTaskIds)
                    onNavigateBack()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFDC2626),
                    contentColor = Color.White
                )
            ) {
                Text(text = "Delete", fontSize = 16.sp)
            }
        } else {
            Button(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(24.dp),
                onClick = onNavigateBack
            ) {
                Text(text = "Cancel", fontSize = 16.sp)
            }
        }
    }



    Box(modifier = Modifier
        .fillMaxSize()
        .navigationBarsPadding()) {
        Button(modifier = Modifier
            .align(Alignment.BottomEnd)
            .padding(24.dp),onClick = {
            if (allSelected) {
                selectedTaskIds.removeAll(currentTaskIds)
            } else {
                val missingIds = currentTaskIds.filterNot { it in selectedTaskIds }
                selectedTaskIds.addAll(missingIds)
            }
        }) {
            Text(text =  if (allSelected) "Deselect All" else "Select All",
                fontSize = 16.sp)
        }
    }
}
