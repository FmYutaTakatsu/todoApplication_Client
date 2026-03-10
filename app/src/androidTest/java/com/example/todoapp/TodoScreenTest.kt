package com.example.todoapp

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.todoapp.domain.model.TodoItem
import com.example.todoapp.presentation.TodoScreen
import com.example.todoapp.ui.theme.ToDoAppTheme
import org.junit.Rule
import org.junit.Test

class TodoScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun todoItemCard_displaysCorrectly() {
        // Given
        val todo = TodoItem(
            id = 1,
            title = "テストToDo",
            description = "テスト説明",
            isCompleted = false
        )

        // When
        composeTestRule.setContent {
            ToDoAppTheme {
                TodoItemCard(
                    todoItem = todo,
                    onToggleComplete = {},
                    onDelete = {}
                )
            }
        }

        // Then
        composeTestRule
            .onNodeWithText("テストToDo")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("テスト説明")
            .assertIsDisplayed()
    }

    @Test
    fun todoItemCard_checkboxWorks() {
        // Given
        val todo = TodoItem(
            id = 1,
            title = "テストToDo",
            description = "",
            isCompleted = false
        )

        var toggledId: Int? = null

        // When
        composeTestRule.setContent {
            ToDoAppTheme {
                TodoItemCard(
                    todoItem = todo,
                    onToggleComplete = { toggledId = it },
                    onDelete = {}
                )
            }
        }

        // Then
        composeTestRule
            .onNode(hasContentDescription(""))
            .performClick()

        assert(toggledId == 1)
    }

    @Test
    fun todoItemCard_deleteButtonWorks() {
        // Given
        val todo = TodoItem(
            id = 1,
            title = "テストToDo",
            description = "",
            isCompleted = false
        )

        var deletedId: Int? = null

        // When
        composeTestRule.setContent {
            ToDoAppTheme {
                TodoItemCard(
                    todoItem = todo,
                    onToggleComplete = {},
                    onDelete = { deletedId = it }
                )
            }
        }

        // Then
        composeTestRule
            .onNodeWithContentDescription("削除")
            .performClick()

        assert(deletedId == 1)
    }

    @Test
    fun addTodoDialog_validationWorks() {
        // When
        composeTestRule.setContent {
            ToDoAppTheme {
                TodoScreen()
            }
        }

        // FABをクリックしてダイアログを開く
        composeTestRule
            .onNodeWithContentDescription("追加")
            .performClick()

        // 追加ボタンが無効であることを確認
        composeTestRule
            .onNodeWithText("追加")
            .assertIsNotEnabled()

        // タイトルを入力
        composeTestRule
            .onNodeWithText("タイトル")
            .performTextInput("新しいToDo")

        // 追加ボタンが有効になることを確認
        composeTestRule
            .onNodeWithText("追加")
            .assertIsEnabled()
    }
}