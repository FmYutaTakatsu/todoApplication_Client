package com.example.todoapp.domain.usecase

import com.example.todoapp.data.RetrofitInstance
import com.example.todoapp.data.apiCall
import com.example.todoapp.domain.model.TodoItem
import com.example.todoapp.domain.repository.TodoRepository
import com.example.todoapp.domain.usecase.base.NoParamFlowUseCase
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

// 全てのTodoを取得するUseCase
class GetAllTodosUseCase @Inject constructor(
    private val repository: TodoRepository
) : NoParamFlowUseCase<List<TodoItem>>() {
    override suspend fun execute(): Flow<List<TodoItem>> {
        val localTodos = repository.getAllTodos()

        val apiService = RetrofitInstance.api
        val dbTodos = apiCall { apiService.getTodoItems() }

        return localTodos
    }
}