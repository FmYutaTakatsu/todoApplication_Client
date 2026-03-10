package com.example.todoapp.domain.repository

import com.example.todoapp.domain.model.TodoItem
import kotlinx.coroutines.flow.Flow

interface TodoRepository {

    /**
     * 全てのToDoを取得
     */
    fun getAllTodos(): Flow<List<TodoItem>>

    /**
     * IDでToDoを取得
     */
    suspend fun getTodoById(id: Int): TodoItem?

    /**
     * ToDoを追加
     */
    suspend fun insertTodo(todo: TodoItem): Long

    /**
     * ToDoを更新
     */
    suspend fun updateTodo(todo: TodoItem)

    /**
     * ToDoを削除
     */
    suspend fun deleteTodo(id: Int)

    /**
     * 完了状態を切り替え
     */
    suspend fun toggleTodoComplete(id: Int)
}