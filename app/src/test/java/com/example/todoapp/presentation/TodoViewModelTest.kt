package com.example.todoapp.presentation

import app.cash.turbine.test
import com.example.todoapp.domain.model.TodoItem
import com.example.todoapp.domain.usecase.*
import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TodoViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var getAllTodosUseCase: GetAllTodosUseCase
    private lateinit var addTodoUseCase: AddTodoUseCase
    private lateinit var deleteTodoUseCase: DeleteTodoUseCase
    private lateinit var toggleTodoCompleteUseCase: ToggleTodoCompleteUseCase

    private lateinit var viewModel: TodoViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)

        getAllTodosUseCase = mockk()
        addTodoUseCase = mockk(relaxed = true)
        deleteTodoUseCase = mockk(relaxed = true)
        toggleTodoCompleteUseCase = mockk(relaxed = true)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `初期化時にToDoリストが読み込まれること`() = runTest {
        // Given
        val testTodos = listOf(
            TodoItem(1, "ToDo 1", "Description 1"),
            TodoItem(2, "ToDo 2", "Description 2")
        )

        coEvery { getAllTodosUseCase() } returns flowOf(testTodos)

        // When
        viewModel = TodoViewModel(
            getAllTodosUseCase,
            addTodoUseCase,
            deleteTodoUseCase,
            toggleTodoCompleteUseCase
        )

        advanceUntilIdle()

        // Then
        viewModel.uiState.test {
            val state = awaitItem()
            assertThat(state.todos).isEqualTo(testTodos)
            assertThat(state.isLoading).isFalse()
            assertThat(state.errorMessage).isNull()
        }
    }

    @Test
    fun `ToDoの追加が成功すること`() = runTest {
        // Given
        coEvery { getAllTodosUseCase() } returns flowOf(emptyList())
        coEvery {
            addTodoUseCase(any())
        } returns 1L

        viewModel = TodoViewModel(
            getAllTodosUseCase,
            addTodoUseCase,
            deleteTodoUseCase,
            toggleTodoCompleteUseCase
        )

        advanceUntilIdle()

        // When
        viewModel.addTodo("新しいToDo", "説明")
        advanceUntilIdle()

        // Then
        coVerify {
            addTodoUseCase(
                AddTodoUseCase.Params(
                    title = "新しいToDo",
                    description = "説明"
                )
            )
        }
    }

    @Test
    fun `ToDoの削除が成功すること`() = runTest {
        // Given
        coEvery { getAllTodosUseCase() } returns flowOf(emptyList())

        viewModel = TodoViewModel(
            getAllTodosUseCase,
            addTodoUseCase,
            deleteTodoUseCase,
            toggleTodoCompleteUseCase
        )

        advanceUntilIdle()

        // When
        viewModel.deleteTodo(1)
        advanceUntilIdle()

        // Then
        coVerify { deleteTodoUseCase(1) }
    }

    @Test
    fun `ToDoの完了状態切り替えが成功すること`() = runTest {
        // Given
        coEvery { getAllTodosUseCase() } returns flowOf(emptyList())

        viewModel = TodoViewModel(
            getAllTodosUseCase,
            addTodoUseCase,
            deleteTodoUseCase,
            toggleTodoCompleteUseCase
        )

        advanceUntilIdle()

        // When
        viewModel.toggleTodoComplete(1)
        advanceUntilIdle()

        // Then
        coVerify { toggleTodoCompleteUseCase(1) }
    }

    @Test
    fun `エラー発生時にエラーメッセージが設定されること`() = runTest {
        // Given
        val errorMessage = "エラーが発生しました"
        coEvery { getAllTodosUseCase() } throws Exception(errorMessage)

        // When
        viewModel = TodoViewModel(
            getAllTodosUseCase,
            addTodoUseCase,
            deleteTodoUseCase,
            toggleTodoCompleteUseCase
        )

        advanceUntilIdle()

        // Then
        viewModel.uiState.test {
            val state = awaitItem()
            assertThat(state.errorMessage).contains(errorMessage)
            assertThat(state.isLoading).isFalse()
        }
    }
}