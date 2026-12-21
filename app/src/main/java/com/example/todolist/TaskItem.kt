package com.example.todolist

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedButton



@Composable
fun TaskItem(
    task: Task,
    viewModel: TodoViewModel = viewModel(),
    isDeleting: Boolean
) {
    var selectedTaskIds = viewModel.selectedTaskIds
    var isSelected by remember { mutableStateOf((false)) }
    var expanded by remember { mutableStateOf(false) }
    var modifyTask by remember { mutableStateOf(false) }
    var onEditMode by remember { mutableStateOf(false) }
    var editedTaskLabel by remember { mutableStateOf("") }
    var editedTaskDescription by remember { mutableStateOf("") }
    var editedTaskStatus by remember { mutableStateOf(TaskStatus.PENDING) }
    var pressOffset by remember { mutableStateOf(DpOffset.Zero) }
    val scope = rememberCoroutineScope()
    val scale = remember { Animatable(1f) }
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val rotationAngle by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "ArrowRotation"
    )
    val timeStampLabel = if (task.editedAt != null) {
        "Edited ${task.editedAt}"
    } else {
        "Added ${task.createdAt}"
    }



    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFF2F2F2), RoundedCornerShape(12.dp))
            .padding(4.dp)
            .pointerInput(task) {
                detectTapGestures(
                    onTap = {
                        if (task.description.isNotBlank()) {
                            expanded = !expanded
                        }
                    },
                    onLongPress = {  offset ->
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)

                        scope.launch {
                            scale.animateTo(0.95f, animationSpec = tween(100))
                            scale.animateTo(1f, animationSpec = tween(150))
                        }
                        pressOffset = with(density) {
                            DpOffset(
                                x = offset.x.toDp(),
                                y = (offset.y - size.height).toDp()
                            )
                        }
                        modifyTask = true
                        editedTaskLabel = task.label
                        editedTaskDescription = task.description
                        editedTaskStatus = task.status

                    }
                )
            }
    ) {
        DropdownMenu(expanded = modifyTask, onDismissRequest = {modifyTask = false},offset = pressOffset ) {
            DropdownMenuItem(text = { Text("Edit")},
                onClick = { onEditMode = true
                    modifyTask = false
                },
                leadingIcon = { Icon(Icons.Outlined.Edit, contentDescription = null) }
            )
            DropdownMenuItem(text = { Text("Delete")},
                onClick = { viewModel.deleteTask(task)
                    modifyTask = false
                },
                leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null) }
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (isDeleting) {
                Checkbox(checked = task.id in selectedTaskIds, onCheckedChange = { isChecked ->
                    if (isChecked) {
                        selectedTaskIds.add(task.id)
                    } else {
                        selectedTaskIds.remove(task.id)
                    }
                })
            }
            Text(
                text = task.label,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f).padding(16.dp)
            )
            if (task.description.isNotBlank()) {
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    modifier = Modifier
                        .padding(end = 16.dp)
                        .rotate(rotationAngle)
                )
            }
        }
        if (expanded) {
            Text(
                text = task.description,
                Modifier.padding(start = 48.dp, bottom = 4.dp)
            )
        }
        Row(modifier = Modifier.fillMaxWidth(),horizontalArrangement = Arrangement.SpaceBetween,) {

            Text(
                text = task.status.label,
                fontSize = 12.sp,
                color = Color.Gray
            )

            Text(
            text = timeStampLabel,
            fontSize = 12.sp,
            color = Color.Gray
            )

        }



    }

    Spacer(modifier = Modifier.height(8.dp))

    if (onEditMode) {
        var expanded by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = {
                onEditMode = false
            },
            title = { Text("Edit Task") },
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
                    )
                    Box(modifier = Modifier.padding(16.dp)) {
                        OutlinedButton(
                            onClick = { expanded = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(text = "Status: ${editedTaskStatus.label}")
                        }
                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            TaskStatus.entries.forEach { status ->
                                DropdownMenuItem(
                                    text = { Text(status.label) },
                                    onClick = {
                                        editedTaskStatus = status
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
                        onClick = {
                            onEditMode = false

                        }
                    ) {
                        Text("Cancel")
                    }
                    Button(
                        modifier = Modifier.width(100.dp),
                        onClick = {
                            viewModel.editTask(task, editedTaskLabel, editedTaskDescription, editedTaskStatus)
                            onEditMode = false
                        }
                    ) {
                        Text("Save")
                    }
                }
            }
        )
    }
}

