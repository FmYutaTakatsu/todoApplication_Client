package com.example.todoapp.presentation

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todoapp.data.RetrofitInstance
import com.example.todoapp.domain.model.TodoItem
import com.example.todoapp.domain.usecase.AddTodoUseCase
import com.example.todoapp.domain.usecase.DeleteTodoUseCase
import com.example.todoapp.domain.usecase.GetAllTodosUseCase
import com.example.todoapp.domain.usecase.GetTodoUseCase
import com.example.todoapp.domain.usecase.ToggleTodoCompleteUseCase
import com.example.todoapp.domain.usecase.UpdateTodoUseCase
import com.example.todoapp.presentation.model.TodoUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TodoViewModel @Inject constructor(
    private val getAllTodosUseCase: GetAllTodosUseCase,
    private val getTodoUseCase : GetTodoUseCase,
    private val addTodoUseCase: AddTodoUseCase,
    private val deleteTodoUseCase: DeleteTodoUseCase,
    private val toggleTodoCompleteUseCase: ToggleTodoCompleteUseCase,
    private val updateTodoUseCase: UpdateTodoUseCase
) : ViewModel() {
    // UI状態の保持(private mutable,public immutable)
    private val _uiState = MutableStateFlow(TodoUiState())
    val uiState: StateFlow<TodoUiState> = _uiState.asStateFlow()

    // 通信関連
    private val apiService = RetrofitInstance.api
    val posts: MutableState<List<TodoItem>> = mutableStateOf(emptyList())

    // 初期データの設定
    init {
        loadTodos()
    }

    // ToDoリストの読み込み
    private fun loadTodos() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            try {
                val response = apiService.getTodoItems()
                if (response.isNotEmpty()) {
                    posts.value = response
                    _uiState.update {
                        it.copy(
                            todos = posts.value,
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            todos = emptyList(),
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "読み込みに失敗しました: ${e.message}"
                    )
                }
            }
        }
    }

    // ToDoの追加
    fun addTodo(title: String, description: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val response = apiService.insertInvoke(title, description)
                val todo = TodoItem(
                    id = response,
                    title = title.trim(),
                    description = description.trim(),
                    isCompleted = false
                )

                val list: MutableList<TodoItem> = mutableListOf()
                _uiState.value.todos.forEach { list.add(it) }
                list.add(todo)

                _uiState.update {
                    _uiState.value.todos
                    it.copy(
                        todos = list,
                        isLoading = false,
                        errorMessage = null
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        errorMessage = "追加に失敗しました: ${e.message}"
                    )
                }
            }
        }
    }

    // ToDoの削除
    fun deleteTodo(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                apiService.deleteInvoke(id)

                val list = _uiState.value.todos.toMutableList()
                val todo = getTodoItemToId(id)

                if (todo != null) {
                    val todoIndex = list.indexOf(todo)
                    list.removeAt(todoIndex)
                }

                list.toList()

                _uiState.update {
                    it.copy(
                        todos = list,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(errorMessage = "削除に失敗しました: ${e.message}")
                }
            }
        }
    }

    // ToDoの完了状態切り替え
    fun toggleTodoUpdate(id: Int,flag: Boolean) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            try {
                // 現在のフラグの反対側の意味を持つ整数を渡す
                val i = if (!flag) 1 else 0
                apiService.toggleTodoUpdate(id, i)

                val list = _uiState.value.todos.toMutableList()
                val todo = getTodoItemToId(id)

                if (todo != null) {
                    val item = TodoItem(
                        id = todo.id,
                        title = todo.title.trim(),
                        description = todo.description.trim(),
                        isCompleted = !flag
                    )

                    val todoIndex = list.indexOf(todo)
                    list.removeAt(todoIndex)
                    list.add(todoIndex, item)
                }

                list.toList()

                _uiState.update {
                    it.copy(
                        todos = list,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(errorMessage = "チェックボックスの更新に失敗しました: ${e.message}")
                }
            }
        }
    }

    // ToDoの内容更新
    fun contextTodoUpdate(todoItem: TodoItem) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            try {
                apiService.contextTodoUpdate(todoItem.id, todoItem.title, todoItem.description)

                val list = _uiState.value.todos.toMutableList()
                val todo = getTodoItemToId(todoItem.id)

                if (todo != null) {
                    val todoIndex = list.indexOf(todo)
                    list.removeAt(todoIndex)
                    list.add(todoIndex, todoItem)
                }

                list.toList()

                _uiState.update {
                    it.copy(
                        todos = list,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(errorMessage = "内容の更新に失敗しました: ${e.message}")
                }
            }
        }
    }

    fun getTodoItemToId(id: Int): TodoItem? {
        return _uiState.value.todos.find { it.id == id }
    }

    // エラーメッセージのクリア
    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}