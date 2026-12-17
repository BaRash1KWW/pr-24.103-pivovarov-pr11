package com.example.pr_24103_pivovarov_pr11

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.CalendarContract
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.example.pr_24103_pivovarov_pr11.ui.theme.TaskManagerTheme
import java.util.Calendar

data class Task(
    val id: Int,
    val title: String,
    val completed: Boolean = false
)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            TaskManagerTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    TaskScreen()
                }
            }
        }
    }
}

@Composable
fun TaskScreen() {

    val context = LocalContext.current

    var taskName by remember {
        mutableStateOf("")
    }

    var errorMessage by remember {
        mutableStateOf("")
    }

    val tasks = remember {
        mutableStateListOf<Task>()
    }

    var nextId by remember {
        mutableIntStateOf(1)
    }

    val completedCount = tasks.count {
        it.completed
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {

        Text(
            text = "Мои задачи",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Планируй свой день!",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = taskName,
            onValueChange = {
                if (it.length <= 50) {
                    taskName = it
                    errorMessage = ""
                }
            },
            modifier = Modifier.fillMaxWidth(),
            label = {
                Text("Введите задачу")
            },
            placeholder = {
                Text("Например: Сделать домашнее задание")
            },
            singleLine = true,
            supportingText = {
                Text("${taskName.length}/50")
            }
        )

        if (errorMessage.isNotEmpty()) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = {

                if (taskName.isBlank()) {

                    errorMessage = "Введите название задачи!"

                } else {

                    tasks.add(
                        Task(
                            id = nextId,
                            title = taskName.trim()
                        )
                    )

                    nextId++
                    taskName = ""
                    errorMessage = ""
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Добавить"
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = "Добавить задачу",
                style = MaterialTheme.typography.labelLarge
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {

            Column(
                modifier = Modifier.padding(16.dp)
            ) {

                Text(
                    text = "Статистика задач",
                    style = MaterialTheme.typography.titleLarge
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Всего задач: ${tasks.size}",
                    style = MaterialTheme.typography.bodyLarge
                )

                Text(
                    text = "Выполнено: $completedCount",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = "Осталось: ${tasks.size - completedCount}",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Список задач",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(10.dp))

        if (tasks.isEmpty()) {

            Text(
                text = "Пока нет задач. Добавьте первую!",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            items(
                items = tasks,
                key = { it.id }
            ) { task ->

                TaskItem(
                    task = task,

                    onCheckedChange = { checked ->

                        val index = tasks.indexOfFirst {
                            it.id == task.id
                        }

                        if (index != -1) {
                            tasks[index] = task.copy(
                                completed = checked
                            )
                        }
                    },

                    onDelete = {
                        tasks.removeAll {
                            it.id == task.id
                        }
                    },

                    onCalendar = {
                        addToCalendar(context, task.title)
                    }
                )
            }
        }
    }
}

@Composable
fun TaskItem(
    task: Task,
    onCheckedChange: (Boolean) -> Unit,
    onDelete: () -> Unit,
    onCalendar: () -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Checkbox(
                checked = task.completed,
                onCheckedChange = onCheckedChange
            )

            Text(
                text = task.title,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium,
                textDecoration = if (task.completed) {
                    TextDecoration.LineThrough
                } else {
                    TextDecoration.None
                }
            )

            IconButton(
                onClick = onCalendar
            ) {
                Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = "Добавить в календарь",
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            IconButton(
                onClick = onDelete
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Удалить задачу",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

fun addToCalendar(
    context: Context,
    title: String
) {

    val calendar = Calendar.getInstance()

    calendar.add(Calendar.DAY_OF_MONTH, 0)
    calendar.set(Calendar.HOUR_OF_DAY, 9)
    calendar.set(Calendar.MINUTE, 0)
    calendar.set(Calendar.SECOND, 0)

    val startTime = calendar.timeInMillis
    val endTime = startTime + 60 * 60 * 1000

    val intent = Intent(Intent.ACTION_INSERT).apply {

        data = CalendarContract.Events.CONTENT_URI

        putExtra(
            CalendarContract.Events.TITLE,
            title
        )

        putExtra(
            CalendarContract.Events.DESCRIPTION,
            "Задача из приложения Мои задачи"
        )

        putExtra(
            CalendarContract.EXTRA_EVENT_BEGIN_TIME,
            startTime
        )

        putExtra(
            CalendarContract.EXTRA_EVENT_END_TIME,
            endTime
        )
    }

    try {

        context.startActivity(intent)

    } catch (e: ActivityNotFoundException) {

        Toast.makeText(
            context,
            "Приложение календаря не найдено",
            Toast.LENGTH_SHORT
        ).show()
    }
}