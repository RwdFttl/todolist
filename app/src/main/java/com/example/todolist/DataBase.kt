package com.example.todolist

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import androidx.room.TypeConverter
import androidx.room.TypeConverters


@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey val id: String,
    val label: String,
    val description: String = "",
    val isDone: Boolean = false,
    val createdAt: String,
    val editedAt: String? = null,
    val status: TaskStatus = TaskStatus.PENDING
)

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY rowid ASC")
    fun observeTasks(): Flow<List<Task>>

    @Query("SELECT * FROM tasks WHERE status = 'PENDING'")
    fun getPendingTasks(): Flow<List<Task>>

    @Query("SELECT * FROM tasks WHERE status = 'IN_PROGRESS'")
    fun getInProgressTasks(): Flow<List<Task>>

    @Query("SELECT * FROM tasks WHERE status = 'DONE'")
    fun getDoneTasks(): Flow<List<Task>>

    @Query("DELETE FROM tasks WHERE id IN (:ids)")
    suspend fun deleteSelectedTasks(ids: List<String>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: Task)

    @Update
    suspend fun updateTask(task: Task)

    @Delete
    suspend fun deleteTask(task: Task)
}
class StatusConverter {
    @TypeConverter
    fun fromStatus(status: TaskStatus): String = status.name

    @TypeConverter
    fun toStatus(value: String): TaskStatus = TaskStatus.valueOf(value)
}
@Database(entities = [Task::class], version = 2)
@TypeConverters(StatusConverter::class)
abstract class TodoDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao

    companion object {
        @Volatile
        private var INSTANCE: TodoDatabase? = null

        fun getInstance(context: Context): TodoDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                                context.applicationContext,
                                TodoDatabase::class.java,
                                "todo_DataBase"
                            ).fallbackToDestructiveMigration(false).build().also { INSTANCE = it }
            }
        }
    }
}