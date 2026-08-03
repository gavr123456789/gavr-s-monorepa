package org.example.project

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class State {
    var tasks: MutableList<Task> = mutableStateListOf(
        newTask("buy milk")
    )

    var selectedTask by mutableStateOf<Task?>(null)

    var descriptionOfTheSelected by mutableStateOf<String>("")

    fun addTask(text: String, desc: String = "") {
        println(text)
        tasks.add(newTask(text, desc))
    }
    fun removeSelectedTask() {
        tasks.removeIf { it.id == selectedTask?.id }
    }
    fun selectedChanged(task: Task) {
        descriptionOfTheSelected = task.desc
        selectedTask = task
    }

    fun changeDescOfTheSelected(str: String) {
        descriptionOfTheSelected = str
        selectedTask?.desc = str
        1
    }
}

data class Task(
    val text: String,
    val done: Boolean,
    var desc: String,
    val id: Int)

var counter: Int = -1

fun newTask(text: String, desk: String = "") = Task(text, false, desk, id = counter++)
