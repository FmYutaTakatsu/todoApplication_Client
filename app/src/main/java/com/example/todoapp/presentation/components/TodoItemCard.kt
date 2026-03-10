package com.example.todoapp.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.todoapp.domain.model.TodoItem

@Composable
fun TodoItemCard(
    todoItem: TodoItem,
    onToggleComplete: () -> Unit,
    onUpdate: (Int) -> Unit,
    onDelete: (Int) -> Unit
) {
    val checkState = remember { mutableStateOf(todoItem.isCompleted) }
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // チェックボックス
            Checkbox(
                checked = checkState.value,
                onCheckedChange = { onToggleComplete() }
            )

            Spacer(modifier = Modifier.width(8.dp))

            // ToDoの内容
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = todoItem.title,
                    style = MaterialTheme.typography.titleMedium,
                    textDecoration = if (todoItem.isCompleted) {
                        TextDecoration.LineThrough
                    } else null
                )
                if (todoItem.description.isNotEmpty()) {
                    Text(
                        text = todoItem.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textDecoration = if (todoItem.isCompleted) {
                            TextDecoration.LineThrough
                        } else null
                    )
                }
            }

            // 更新ボタン
            IconButton(onClick = { onUpdate(todoItem.id) }) {
                Icon(
                    imageVector = Icons.Default.Build,
                    contentDescription = "更新",
                )
            }

            // 削除ボタン
            IconButton(onClick = { onDelete(todoItem.id) }) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "削除",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}