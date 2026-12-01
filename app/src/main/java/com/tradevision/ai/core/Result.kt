package com.tradevision.ai.core

/** Minimal result type used across repository → ViewModel → UI boundaries. */
sealed interface AppResult<out T> {
    data object Loading : AppResult<Nothing>
    data class Success<out T>(val data: T) : AppResult<T>
    data class Failure(val error: AppError) : AppResult<Nothing>
}

fun <T> AppResult<T>.getOrNull(): T? = (this as? AppResult.Success)?.data

fun <T, R> AppResult<T>.map(transform: (T) -> R): AppResult<R> = when (this) {
    is AppResult.Success -> AppResult.Success(transform(data))
    is AppResult.Failure -> AppResult.Failure(error)
    AppResult.Loading -> AppResult.Loading
}
