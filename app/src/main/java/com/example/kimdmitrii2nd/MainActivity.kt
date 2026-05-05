package com.example.kimdmitrii2nd

import android.content.SharedPreferences
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.kimdmitrii2nd.ui.theme.KimDmitrii2ndTheme
import org.json.JSONArray
import org.json.JSONObject

private const val PREFS_NAME = "todo_prefs"
private const val ITEMS_KEY = "items"

data class TodoItem(
    val id: Long,
    val text: String,
    val done: Boolean = false
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)

        setContent {
            KimDmitrii2ndTheme {
                TodoListScreen(
                    initialItems = loadItems(prefs),
                    onItemsChanged = { saveItems(prefs, it) }
                )
            }
        }
    }
}

@Composable
fun TodoListScreen(
    initialItems: List<TodoItem> = emptyList(),
    onItemsChanged: (List<TodoItem>) -> Unit = {}
) {
    var items by remember { mutableStateOf(initialItems) }
    var newText by remember { mutableStateOf("") }
    var editingId by remember { mutableStateOf<Long?>(null) }
    var editText by remember { mutableStateOf("") }

    fun updateItems(updated: List<TodoItem>) {
        items = updated
        onItemsChanged(updated)
    }

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Список дел",
                style = MaterialTheme.typography.headlineMedium
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = newText,
                    onValueChange = { newText = it },
                    modifier = Modifier.weight(1f),
                    label = { Text("Новое дело") },
                    singleLine = true
                )
                Button(
                    onClick = {
                        val text = newText.trim()
                        if (text.isNotEmpty()) {
                            updateItems(items + TodoItem(System.currentTimeMillis(), text))
                            newText = ""
                        }
                    }
                ) {
                    Text("Добавить")
                }
            }

            if (items.isEmpty()) {
                Text(
                    text = "Пока ничего нет",
                    color = Color.Gray,
                    modifier = Modifier.padding(top = 12.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(items, key = { it.id }) { item ->
                        TodoItemRow(
                            item = item,
                            isEditing = editingId == item.id,
                            editText = editText,
                            onEditTextChanged = { editText = it },
                            onCheckedChange = { checked ->
                                updateItems(
                                    items.map {
                                        if (it.id == item.id) it.copy(done = checked) else it
                                    }
                                )
                            },
                            onEditClick = {
                                editingId = item.id
                                editText = item.text
                            },
                            onSaveEdit = {
                                val text = editText.trim()
                                if (text.isNotEmpty()) {
                                    updateItems(
                                        items.map {
                                            if (it.id == item.id) it.copy(text = text) else it
                                        }
                                    )
                                }
                                editingId = null
                                editText = ""
                            },
                            onCancelEdit = {
                                editingId = null
                                editText = ""
                            },
                            onDeleteClick = {
                                updateItems(items.filterNot { it.id == item.id })
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TodoItemRow(
    item: TodoItem,
    isEditing: Boolean,
    editText: String,
    onEditTextChanged: (String) -> Unit,
    onCheckedChange: (Boolean) -> Unit,
    onEditClick: () -> Unit,
    onSaveEdit: () -> Unit,
    onCancelEdit: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = if (item.done) Color(0xFFE8F5E9) else Color(0xFFF7F7F7)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (isEditing) {
                OutlinedTextField(
                    value = editText,
                    onValueChange = onEditTextChanged,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Изменить") },
                    singleLine = true
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onCancelEdit) {
                        Text("Отмена")
                    }
                    Button(onClick = onSaveEdit) {
                        Text("Сохранить")
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = item.done,
                        onCheckedChange = onCheckedChange
                    )
                    Text(
                        text = item.text,
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 8.dp),
                        color = if (item.done) Color.Gray else Color.Unspecified,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            textDecoration = if (item.done) {
                                TextDecoration.LineThrough
                            } else {
                                TextDecoration.None
                            }
                        )
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(onClick = onEditClick) {
                        Text("Изменить")
                    }
                    TextButton(onClick = onDeleteClick) {
                        Text("Удалить")
                    }
                }
            }
        }
    }
}

private fun loadItems(prefs: SharedPreferences): List<TodoItem> {
    val rawItems = prefs.getString(ITEMS_KEY, null) ?: return emptyList()

    return runCatching {
        val array = JSONArray(rawItems)
        buildList {
            for (index in 0 until array.length()) {
                val item = array.getJSONObject(index)
                val text = item.optString("text").trim()
                if (text.isNotEmpty()) {
                    add(
                        TodoItem(
                            id = item.optLong("id"),
                            text = text,
                            done = item.optBoolean("done")
                        )
                    )
                }
            }
        }
    }.getOrDefault(emptyList())
}

private fun saveItems(prefs: SharedPreferences, items: List<TodoItem>) {
    val array = JSONArray()
    items.forEach { item ->
        array.put(
            JSONObject()
                .put("id", item.id)
                .put("text", item.text)
                .put("done", item.done)
        )
    }

    prefs.edit()
        .putString(ITEMS_KEY, array.toString())
        .apply()
}

@Preview(showBackground = true)
@Composable
fun TodoListScreenPreview() {
    KimDmitrii2ndTheme {
        TodoListScreen(
            initialItems = listOf(
                TodoItem(1, "Купить хлеб"),
                TodoItem(2, "Сделать домашку", done = true)
            )
        )
    }
}
