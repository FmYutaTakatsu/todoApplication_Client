package com.example.todoapp.domain.model

import com.example.todoapp.IntToBooleanTypeAdapter
import com.google.gson.annotations.JsonAdapter

data class TodoItem(
    val id: Int,
    val title: String,
    val description: String = "",
    @JsonAdapter(IntToBooleanTypeAdapter::class)
    val isCompleted: Boolean
)