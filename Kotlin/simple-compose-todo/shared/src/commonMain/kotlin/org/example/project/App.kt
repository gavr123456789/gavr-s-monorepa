package org.example.project

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp


@Composable
fun TaskItem(task: Task, setSelected: (Task) -> Unit, getSelected: () -> Task?) {
    Row (modifier = Modifier
        .fillMaxWidth()
        .clickable { setSelected(task) }
        .padding(16.dp)
    ){
        Text(
            text = task.text,
            color = if (task == getSelected())
                MaterialTheme.colorScheme.primary
            else
                MaterialTheme.colorScheme.error
        )
    }
}


@Composable
fun ListOfTasks(state: State) {
    val tasks = state.tasks
    Row (Modifier.fillMaxSize()){
        // task list
        SelectableList(state, modifier = Modifier.weight(1f))
        // description
        MultiLineInput(state, modifier = Modifier.width(300.dp))
    }
}


@Composable
@Preview
fun App() {
    MaterialTheme (colorScheme = darkColorScheme()) {
        var state by remember { mutableStateOf(State()) }
        var newTaskName by remember { mutableStateOf("") }
        val addNewTask = { state.addTask(newTaskName) }
        val removeNewTask = { state.removeSelectedTask() }

        Column(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.primaryContainer)
                .safeContentPadding()
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // + -
            Row {
                SubmitTextField(
                    value = newTaskName,
                    onValueChange = {newTaskName = it},
                    onSubmit = addNewTask
                )
                Button(onClick = addNewTask) {
                    Text("+")
                }
                Button(onClick = removeNewTask) {
                    Text("-")
                }
            }
            // tasks
            ListOfTasks(state)
        }
    }
}