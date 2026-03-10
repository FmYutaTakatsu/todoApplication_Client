package com.example.todoapp.data

import com.example.todoapp.domain.model.TodoItem
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.*
import java.io.IOException

interface ApiService {
    @GET("todoItems.php")
    suspend fun getTodoItems(): List<TodoItem>

    @POST("insert.php")
    suspend fun insertInvoke(
        @Query("title") title: String,
        @Query("description") description: String
    ): Int

    @POST("delete.php")
    suspend fun deleteInvoke(
        @Query("id") id: Int
    )

    @POST("toggleTodoUpdate.php")
    suspend fun toggleTodoUpdate(
        @Query("id") id: Int,
        @Query("isCompleted") isCompleted: Int
    )

    @POST("contextTodoUpdate.php")
    suspend fun contextTodoUpdate(
        @Query("id") id: Int,
        @Query("title") title: String,
        @Query("description") description: String
    )
}

sealed interface ApiResult<out T> {
    data class Success<T>(val value: T) : ApiResult<T>
    sealed interface Failure : ApiResult<Nothing> {
        data class Http(val code: Int,val body: String?) : Failure
        data class Network(val throwable: Throwable) : Failure
        data class Unknown(val throwable: Throwable) : Failure
    }
}

suspend inline fun <T> apiCall(crossinline block: suspend () -> T): ApiResult<T> =
    try {
        ApiResult.Success(block())
    }catch(e: HttpException) {
        ApiResult.Failure.Http(e.code(),e.response()?.errorBody()?.string())
    }catch (e: IOException){
        ApiResult.Failure.Network(e)
    }catch(e: Throwable) {
        ApiResult.Failure.Unknown(e)
    }

object RetrofitInstance{
    var gson: Gson = GsonBuilder()
        .setLenient()
        .create()
    private const val BASE_URL = "http://192.168.1.109:8888/todoapi/";
    val api: ApiService by lazy{
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
        retrofit.create(ApiService::class.java)
    }
}