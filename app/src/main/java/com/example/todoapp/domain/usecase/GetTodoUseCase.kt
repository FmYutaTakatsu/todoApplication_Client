package com.example.todoapp.domain.usecase

import com.example.todoapp.domain.model.TodoItem
import com.example.todoapp.domain.repository.TodoRepository
import com.example.todoapp.domain.usecase.base.UseCase
import javax.inject.Inject

// Todoを取得するUseCase
class GetTodoUseCase @Inject constructor(
    private val repository: TodoRepository
) : UseCase<Int, TodoItem?>() {
    override suspend fun execute(parameters: Int): TodoItem? {
        return repository.getTodoById(parameters)
    }
}