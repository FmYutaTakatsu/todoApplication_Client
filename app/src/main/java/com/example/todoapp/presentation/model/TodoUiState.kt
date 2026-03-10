package com.example.todoapp.presentation.model

import com.example.todoapp.domain.model.TodoItem

// ToDoリスト画面のUI状態
data class TodoUiState(
    val todos: List<TodoItem> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)