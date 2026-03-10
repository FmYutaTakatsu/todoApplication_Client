package com.example.todoapp.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.todoapp.presentation.components.TodoItemCard
import com.example.todoapp.presentation.components.AddTodoDialog
import com.example.todoapp.presentation.components.UpdateTodoDialog
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoScreen(
    viewModel: TodoViewModel = viewModel()
) {
    // ViewModelの状態を監視
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Snackbar関連
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // 追加用ダイアログの表示状態
    var showAddDialog by remember { mutableStateOf(false) }

    // 更新用ダイアログ状態、情報
    var showUpdateDialog by remember { mutableStateOf(false) }
    var updateTodoId = 0

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ToDoアプリ") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true }
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "追加"
                )
            }
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // ローディング表示
            if (uiState.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            } else if (uiState.todos.isEmpty()) {
                // 空の状態
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "ToDoがありません\n+ボタンで追加できます",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                // ToDoリスト表示
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = uiState.todos,
                        key = { it.id }
                    ) { todo ->
                        TodoItemCard(
                            todoItem = todo,
                            onToggleComplete = { viewModel.toggleTodoUpdate(todo.id,todo.isCompleted) },
                            onUpdate = {
                                updateTodoId = it
                                showUpdateDialog = true
                            },
                            onDelete = { viewModel.deleteTodo(it) }
                        )
                    }
                }
            }
        }

        // エラーメッセージ表示
        uiState.errorMessage?.let { error ->
            scope.launch {
                snackbarHostState.showSnackbar(
                    message = error,
                    duration = SnackbarDuration.Long
                )
            }
            Text(error)
        }

        // 追加ダイアログ
        if (showAddDialog) {
            AddTodoDialog(
                onDismiss = { showAddDialog = false },
                onAdd = { title, description ->
                    viewModel.addTodo(title, description)
                    showAddDialog = false
                }
            )
        }

        // 更新ダイアログ
        if (showUpdateDialog) {
            val todo = uiState.todos.find { it.id == updateTodoId }
            if (todo != null) {
                UpdateTodoDialog(
                    onDismiss = { showUpdateDialog = false },
                    onUpdate = { todo ->
                        viewModel.contextTodoUpdate(todo)
                        showUpdateDialog = false
                    },
                    todo
                )
            }
        }
    }
}