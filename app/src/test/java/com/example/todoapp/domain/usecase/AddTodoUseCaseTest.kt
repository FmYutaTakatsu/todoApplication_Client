package com.example.todoapp.domain.usecase

import com.example.todoapp.domain.model.TodoItem
import com.example.todoapp.domain.repository.TodoRepository
import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class AddTodoUseCaseTest {

    private lateinit var repository: TodoRepository
    private lateinit var useCase: AddTodoUseCase

    @Before
    fun setup() {
        repository = mockk()
        useCase = AddTodoUseCase(repository)
    }

    @Test
    fun `正常なToDoの追加が成功すること`() = runTest {
        // Given
        val title = "テストToDo"
        val description = "テスト説明"
        val expectedId = 1L

        coEvery {
            repository.insertTodo(any())
        } returns expectedId

        // When
        val result = useCase(
            AddTodoUseCase.Params(
                title = title,
                description = description
            )
        )

        // Then
        assertThat(result).isEqualTo(expectedId)
        coVerify {
            repository.insertTodo(
                match { todo ->
                    todo.title == title &&
                            todo.description == description &&
                            !todo.isCompleted
                }
            )
        }
    }

    @Test(expected = IllegalArgumentException::class)
    fun `空のタイトルでエラーが発生すること`() = runTest {
        // Given
        val title = ""
        val description = "テスト説明"

        // When & Then
        useCase(
            AddTodoUseCase.Params(
                title = title,
                description = description
            )
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun `タイトルが100文字を超えるとエラーが発生すること`() = runTest {
        // Given
        val title = "あ".repeat(101)
        val description = "テスト説明"

        // When & Then
        useCase(
            AddTodoUseCase.Params(
                title = title,
                description = description
            )
        )
    }

    @Test
    fun `タイトルの前後の空白が削除されること`() = runTest {
        // Given
        val title = "  テストToDo  "
        val description = "  テスト説明  "
        val expectedId = 1L

        coEvery {
            repository.insertTodo(any())
        } returns expectedId

        // When
        useCase(
            AddTodoUseCase.Params(
                title = title,
                description = description
            )
        )

        // Then
        coVerify {
            repository.insertTodo(
                match { todo ->
                    todo.title == "テストToDo" &&
                            todo.description == "テスト説明"
                }
            )
        }
    }
}