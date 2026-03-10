package com.example.todoapp.data.mapper

import com.example.todoapp.domain.model.TodoItem
import com.example.todoapp.data.local.TodoEntity

/**
 * TodoEntity → TodoItem
 */
fun TodoEntity.toDomainModel(): TodoItem {
    return TodoItem(
        id = id,
        title = title,
        description = description,
        isCompleted = isCompleted
    )
}

/**
 * TodoItem → TodoEntity
 */
fun TodoItem.toEntity(): TodoEntity {
    val currentTime = System.currentTimeMillis()
    return TodoEntity(
        id = id,
        title = title,
        description = description,
        isCompleted = isCompleted,
        createdAt = currentTime,
        updatedAt = currentTime
    )
}

/**
 * List<TodoEntity> → List<TodoItem>
 */
fun List<TodoEntity>.toDomainModels(): List<TodoItem> {
    return map { it.toDomainModel() }
}