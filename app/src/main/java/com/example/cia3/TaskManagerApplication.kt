package com.example.cia3

import android.app.Application
import com.example.cia3.data.TaskDatabase
import com.example.cia3.data.TaskRepository

class TaskManagerApplication : Application() {

    val database by lazy { TaskDatabase.getDatabase(this) }
    val repository by lazy { TaskRepository(database.taskDao()) }
}
