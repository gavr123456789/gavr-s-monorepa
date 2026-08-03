package org.example.project

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.dp

@Composable
fun MultiLineInput(state: State, modifier: Modifier) {
    OutlinedTextField(
        value = state.descriptionOfTheSelected,
        onValueChange = {
            state.changeDescOfTheSelected(it)
        },
        label = { Text("Description") },
        modifier = modifier.height(150.dp),
        singleLine = false
    )
}

@Composable
fun SelectableList(state: State, modifier: Modifier) {
    val tasks = state.tasks
    val setSelected = {task: Task -> state.selectedChanged(task)}
    val getSelected = {state.selectedTask}
    LazyColumn(modifier) {
        items(tasks) {task ->
            TaskItem(task, setSelected, getSelected)
        }
    }
}

@Composable
fun SubmitTextField(
    value: String,
    onValueChange: (String) -> Unit = {},
    onSubmit: () -> Unit,
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        modifier = Modifier.onPreviewKeyEvent { event ->
            if (event.key == Key.Enter && event.type == KeyEventType.KeyDown) {
                onSubmit()
                true // Enter обработан, дальше событие не передаём
            } else {
                false
            }
        }
    )
}

