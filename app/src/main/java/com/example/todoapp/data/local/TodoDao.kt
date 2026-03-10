package com.example.todoapp.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface TodoDao {

    /**
     * 全てのToDoを取得(Flowで監視可能)
     */
    @Query("SELECT * FROM todos ORDER BY createdAt DESC")
    fun getAllTodos(): Flow<List<TodoEntity>>

    /**
     * IDでToDoを取得
     */
    @Query("SELECT * FROM todos WHERE id = :id")
    suspend fun getTodoById(id: Int): TodoEntity?

    /**
     * ToDoを挿入
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTodo(todo: TodoEntity): Long

    /**
     * 複数のToDoを挿入
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTodos(todos: List<TodoEntity>)

    /**
     * ToDoを更新
     */
    @Update
    suspend fun updateTodo(todo: TodoEntity)

    /**
     * ToDoを削除
     */
    @Delete
    suspend fun deleteTodo(todo: TodoEntity)

    /**
     * IDでToDoを削除
     */
    @Query("DELETE FROM todos WHERE id = :id")
    suspend fun deleteTodoById(id: Int)

    /**
     * 全てのToDoを削除
     */
    @Query("DELETE FROM todos")
    suspend fun deleteAllTodos()

    /**
     * 完了したToDoのみ取得
     */
    @Query("SELECT * FROM todos WHERE isCompleted = 1 ORDER BY updatedAt DESC")
    fun getCompletedTodos(): Flow<List<TodoEntity>>

    /**
     * 未完了のToDoのみ取得
     */
    @Query("SELECT * FROM todos WHERE isCompleted = 0 ORDER BY createdAt DESC")
    fun getActiveTodos(): Flow<List<TodoEntity>>
}