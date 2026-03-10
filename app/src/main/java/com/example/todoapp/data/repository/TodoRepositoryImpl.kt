package com.example.todoapp.data.repository

import com.example.todoapp.data.ApiService
import com.example.todoapp.domain.model.TodoItem
import com.example.todoapp.data.local.TodoDao
import com.example.todoapp.data.mapper.toDomainModel
import com.example.todoapp.data.mapper.toDomainModels
import com.example.todoapp.data.mapper.toEntity
import com.example.todoapp.domain.repository.TodoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.count
import kotlinx.coroutines.flow.map

class TodoRepositoryImpl(
    private val todoDao: TodoDao,
) : TodoRepository {

    override fun getAllTodos(): Flow<List<TodoItem>> {
        return todoDao.getAllTodos()
            .map { entities -> entities.toDomainModels() }
    }

    override suspend fun getTodoById(id: Int): TodoItem? {
        return todoDao.getTodoById(id)?.toDomainModel()
    }

    override suspend fun insertTodo(todo: TodoItem): Long {
        return todoDao.insertTodo(todo.toEntity())
    }

    override suspend fun updateTodo(todo: TodoItem) {
        todoDao.updateTodo(todo.toEntity())
    }

    override suspend fun deleteTodo(id: Int) {
        todoDao.deleteTodoById(id)
    }

    override suspend fun toggleTodoComplete(id: Int) {
        val todo = todoDao.getTodoById(id) ?: return
        val updatedTodo = todo.copy(
            isCompleted = !todo.isCompleted,
            updatedAt = System.currentTimeMillis()
        )
        todoDao.updateTodo(updatedTodo)
    }
}