package com.example.todoapp.data.repository

import app.cash.turbine.test
import com.example.todoapp.data.local.TodoDao
import com.example.todoapp.data.local.TodoEntity
import com.example.todoapp.domain.model.TodoItem
import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class TodoRepositoryImplTest {

    private lateinit var todoDao: TodoDao
    private lateinit var repository: TodoRepositoryImpl

    @Before
    fun setup() {
        todoDao = mockk()
        repository = TodoRepositoryImpl(todoDao)
    }

    @Test
    fun `全てのToDoが正しく取得できること`() = runTest {
        // Given
        val entities = listOf(
            TodoEntity(1, "ToDo 1", "Description 1", false, 0L, 0L),
            TodoEntity(2, "ToDo 2", "Description 2", true, 0L, 0L)
        )

        coEvery { todoDao.getAllTodos() } returns flowOf(entities)

        // When & Then
        repository.getAllTodos().test {
            val items = awaitItem()
            assertThat(items).hasSize(2)
            assertThat(items[0].id).isEqualTo(1)
            assertThat(items[0].title).isEqualTo("ToDo 1")
            assertThat(items[1].isCompleted).isTrue()
            awaitComplete()
        }
    }

    @Test
    fun `ToDoが正しく挿入されること`() = runTest {
        // Given
        val todo = TodoItem(0, "新しいToDo", "説明", false)
        coEvery { todoDao.insertTodo(any()) } returns 1L

        // When
        val result = repository.insertTodo(todo)

        // Then
        assertThat(result).isEqualTo(1L)
        coVerify {
            todoDao.insertTodo(
                match { entity ->
                    entity.title == "新しいToDo" &&
                            entity.description == "説明" &&
                            !entity.isCompleted
                }
            )
        }
    }

    @Test
    fun `ToDoが正しく削除されること`() = runTest {
        // Given
        val todoId = 1
        coEvery { todoDao.deleteTodoById(todoId) } returns Unit

        // When
        repository.deleteTodo(todoId)

        // Then
        coVerify { todoDao.deleteTodoById(todoId) }
    }

    @Test
    fun `完了状態が正しく切り替わること`() = runTest {
        // Given
        val todoId = 1
        val entity = TodoEntity(
            id = todoId,
            title = "ToDo",
            description = "Description",
            isCompleted = false,
            createdAt = 0L,
            updatedAt = 0L
        )

        coEvery { todoDao.getTodoById(todoId) } returns entity
        coEvery { todoDao.updateTodo(any()) } returns Unit

        // When
        repository.toggleTodoComplete(todoId)

        // Then
        coVerify {
            todoDao.updateTodo(
                match { it.isCompleted }
            )
        }
    }
}