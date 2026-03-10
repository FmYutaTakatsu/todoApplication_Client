package com.example.todoapp.domain.usecase

import com.example.todoapp.domain.repository.TodoRepository
import com.example.todoapp.domain.usecase.base.UseCase
import javax.inject.Inject

// ToDoを削除するUseCase
class DeleteTodoUseCase @Inject constructor(
    private val repository: TodoRepository
) : UseCase<Int, Unit>() {

    override suspend fun execute(parameters: Int) {
        repository.deleteTodo(parameters)
    }
}