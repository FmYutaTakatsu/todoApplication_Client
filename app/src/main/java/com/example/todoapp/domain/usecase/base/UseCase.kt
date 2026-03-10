package com.example.todoapp.domain.usecase.base

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// パラメータを受け取り、結果を返すUseCase
abstract class UseCase<in P,out R>(
    private val coroutineDispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    suspend operator fun invoke(parameters: P): R {
        return withContext(coroutineDispatcher) {
            execute(parameters)
        }
    }

    @Throws(RuntimeException::class)
    protected abstract suspend fun execute(parameters: P): R
}

// パラメータを受け取らず、結果を返すUseCase
abstract class NoParamUseCase<out R>(
    private val coroutineDispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    suspend operator fun invoke(): R {
        return withContext(coroutineDispatcher) {
            execute()
        }
    }

    @Throws(RuntimeException::class)
    protected abstract suspend fun execute(): R
}

// パラメータを受け取り、Flowを返すUseCase
abstract class FlowUseCase<in P, out R>(
    private val coroutineDispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    suspend operator fun invoke(parameters: P): kotlinx.coroutines.flow.Flow<R> {
        return withContext(coroutineDispatcher) {
            execute(parameters)
        }
    }

    @Throws(RuntimeException::class)
    protected abstract suspend fun execute(parameters: P): kotlinx.coroutines.flow.Flow<R>
}

// パラメータを受け取らず、Flowを返すUseCase
abstract class NoParamFlowUseCase<out R>(
    private val coroutineDispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    suspend operator fun invoke(): kotlinx.coroutines.flow.Flow<R> {
        return withContext(coroutineDispatcher) {
            execute()
        }
    }

    @Throws(RuntimeException::class)
    protected abstract suspend fun execute(): kotlinx.coroutines.flow.Flow<R>
}