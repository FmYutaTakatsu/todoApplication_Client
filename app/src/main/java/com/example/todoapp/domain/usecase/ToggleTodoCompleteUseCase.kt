package com.example.todoapp.domain.usecase

import com.example.todoapp.domain.repository.TodoRepository
import com.example.todoapp.domain.usecase.base.UseCase
import javax.inject.Inject

// ToDoの完了状態を切り替えるUseCase
class ToggleTodoCompleteUseCase @Inject constructor(
    private val repository: TodoRepository
) : UseCase<Int, Unit>() {

    override suspend fun execute(parameters: Int) {
        repository.toggleTodoComplete(parameters)
    }
}