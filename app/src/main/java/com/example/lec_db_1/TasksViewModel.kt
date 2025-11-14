package com.example.lec_db_1

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class TasksViewModel(val dao: TaskDao) : ViewModel() {

    var newTaskName = ""

    // Список задач для RecyclerView
    val tasks: LiveData<List<Task>> = dao.getAll()

    fun addTask() {
        viewModelScope.launch {
            if (newTaskName.isNotBlank()) {
                val task = Task()
                task.taskName = newTaskName
                dao.insert(task)
                newTaskName = ""  // опціонально очистити поле
            }
        }
    }

    fun getTask(taskId: Long): LiveData<Task> = dao.get(taskId)

    fun updateTask(taskId: Long, newName: String, done: Boolean) {
        viewModelScope.launch {
            val updatedTask = Task(
                taskId = taskId,
                taskName = newName,
                taskDone = done
            )
            dao.update(updatedTask)
        }
    }
}
