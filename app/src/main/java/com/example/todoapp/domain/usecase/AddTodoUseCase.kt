package com.example.todoapp.domain.usecase

import com.example.todoapp.domain.model.TodoItem
import com.example.todoapp.domain.repository.TodoRepository
import com.example.todoapp.domain.usecase.base.UseCase
import javax.inject.Inject

// ToDoを追加するUseCase
class AddTodoUseCase @Inject constructor(
    private val repository: TodoRepository
): UseCase<AddTodoUseCase.Params, Long>() {
    override suspend fun execute(parameters: Params): Long {
        // ビジネスロジック: タイトルの検証
        if (parameters.title.isBlank()) {
            throw IllegalArgumentException("タイトルを入力してください")
        }

        if (parameters.title.length > 100) {
            throw IllegalArgumentException("タイトルは100文字以内で入力してください")
        }

        val todo = TodoItem(
            id = 0,
            title = parameters.title.trim(),
            description = parameters.description.trim(),
            isCompleted = false
        )

        return repository.insertTodo(todo)
    }

    data class Params(
        val title: String,
        val description: String
    )
}