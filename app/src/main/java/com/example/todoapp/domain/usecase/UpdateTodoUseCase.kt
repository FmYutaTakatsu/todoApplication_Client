package com.example.todoapp.domain.usecase

import com.example.todoapp.domain.model.TodoItem
import com.example.todoapp.domain.repository.TodoRepository
import com.example.todoapp.domain.usecase.base.UseCase
import javax.inject.Inject

// ToDoを更新するUseCase
class UpdateTodoUseCase @Inject constructor(
    private val repository: TodoRepository
) : UseCase<TodoItem,Unit>() {
    override suspend fun execute(parameters: TodoItem) {
        // ビジネスロジック: タイトルの検証
        if (parameters.title.isBlank()) {
            throw IllegalArgumentException("タイトルを入力してください")
        }

        if (parameters.title.length > 100) {
            throw IllegalArgumentException("タイトルは100文字以内で入力してください")
        }

        repository.updateTodo(parameters)
    }
}