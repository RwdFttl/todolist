package com.example.todolist

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val notificationHelper = NotificationHelper(context)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val dao = TodoDatabase.getInstance(context).taskDao()
                val pendingTasks = dao.getPendingTasks().first()

                if (pendingTasks.isNotEmpty()) {
                    val count = pendingTasks.size
                    val message = if (count == 1) {
                        "You have 1 pending task: ${pendingTasks.first().label}"
                    } else {
                        "You have $count pending tasks waiting. Tap to review!"
                    }

                    notificationHelper.showTaskNotification(
                        taskTitle = "Daily To-Do Reminder",
                        taskDescription = message
                    )
                }
            } finally {
                notificationHelper.scheduleDailyReminder()
                pendingResult.finish()
            }
        }
    }
}
